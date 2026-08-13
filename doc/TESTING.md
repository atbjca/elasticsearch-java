# 构建与测试指南

## 1. 精确环境基线

| 项目 | 当前要求 |
|---|---|
| Gradle Wrapper | `gradle-7.5.1-bin.zip` |
| 本地已确认 ZIP | `~/dev/gradle-7.5.1-bin.zip` |
| ZIP SHA-256 | `f6b8596b10cce501591e92f229816aa4046424f3b24d771751b06779d58c8ec4` |
| 标准构建 JDK | JDK 11，与现有 CI 基线一致 |
| 补充构建 | JDK 17 |
| 目标兼容 | Java 8 source/target 和 `--release 8` |
| 集成测试镜像 | `docker.elastic.co/elasticsearch/elasticsearch:7.17.10` |

`gradle/wrapper/gradle-wrapper.properties` 是版本和 `bin`/`all` 类型的唯一依据。其他 Gradle 版本或 `all` 包不能替代 7.5.1 `bin` 包。当前 Wrapper 未声明 `distributionSha256Sum`；本地预热由 `make setup-gradle` / `scripts/setup-gradle-local.sh` 使用本文档批准校验和完成。

使用 SDKMAN 选择本机 JDK 11 后先记录环境：

```bash
java -version
./gradlew --version
shasum -a 256 ~/dev/gradle-7.5.1-bin.zip
unzip -t ~/dev/gradle-7.5.1-bin.zip
```

不要把个人 `JAVA_HOME`、SDKMAN candidate 路径或本地 ZIP 的绝对路径写入仓库配置。编译、测试和缓存可以使用 Gradle 默认目录。

## 1.1 Makefile 入口

仓库根目录提供 `Makefile`（薄封装 `./gradlew`）：

```bash
make help
make setup-gradle          # 预热精确 gradle-7.5.1-bin.zip（默认搜 $HOME/dev，可用 LOCAL_GRADLE_DIR 覆盖）
make check                 # 编译 + checkstyle + forbiddenApis
make test-unit             # 无 Docker 契约/门禁白名单
make build                 # setup + check + test-unit + 生成 POM
make install               # publishToMavenLocal（NES SNAPSHOT）
make publish-local         # build/repository
make deploy                # 上传到 ~/.gradle 配置的 Nexus（副作用：远端写入）
make tree
make stop
```

- `make test` 运行全量 `:java-client:test`，**可能**需要 Docker/Testcontainers；本 change 未将其作为默认门禁。
- `make deploy` 是唯一远端写入入口，读取 `nesNexusUrl`（或 `nexusSnapshotUrl`/`nexusReleaseUrl`）与 `nexusUsername`/`nexusPassword`（或 `nesNexus*`）；**不**把真实 URL/凭据写入仓库。
- `build`/`install` **不**隐式调用 `deploy`。
- 仍可直接使用 `./gradlew ...`；Makefile 不改变构建语义。

当前 Wrapper **未**声明 `distributionSha256Sum`；`setup-gradle` 使用本文档批准的 SHA-256 回退校验。

## 2. 测试分层

| 层级 | 外部条件 | 目的 |
|---|---|---|
| 编译与静态检查 | JDK、Gradle、已解析依赖 | Java 8 编译、Checkstyle、Forbidden APIs |
| 定向单元测试 | 同上，不需要 Docker | JSON、mapper、builder、序列化和 transport 单元行为 |
| 全量测试 | Docker daemon、镜像和资源 | 包含 `ElasticsearchTestServer` 的端到端与集成行为 |
| 发布元数据 | Gradle、Git 信息、依赖仓库 | POM、Gradle metadata、JAR、sources、Javadoc、许可证 |
| 隔离消费者 | 独立 Maven/Gradle 目录和目标 JDK | 最终依赖解析、编译、运行和重复类风险 |

当前项目只有一个 `test` source set，没有独立 `testUnit`/`testIntegration` 任务。任何定向测试命令都必须明确过滤范围；不能把定向通过写成全量通过。

## 3. 无 Docker 快速反馈

编译和静态检查：

```bash
./gradlew \
  :java-client:compileJava \
  :java-client:compileTestJava \
  :java-client:checkstyleMain \
  :java-client:checkstyleTest \
  :java-client:forbiddenApisMain
```

JSON/mapper 定向单元测试：

```bash
./gradlew :java-client:test --tests 'co.elastic.clients.json.*'
```

执行前应检索目标测试是否引用 `ElasticsearchTestServer`、`ElasticsearchContainer` 或外部 endpoint。新增安全逻辑严格遵循 TDD：先提交可复现失败测试，确认失败原因，再编写最小实现并运行相关回归。

## 4. Docker/Testcontainers 全量测试

`ElasticsearchTestServer` 对 7.x 客户端启动 Elasticsearch 7.17.10，默认内存参数为 `-Xms256m -Xmx256m`，部分测试还会构建安装插件的临时镜像。前置条件包括：

- Docker daemon 可访问；
- 能从配置的镜像源获得 Elasticsearch 7.17.10；
- 本机磁盘、内存、端口和启动时间足够；
- 网络或内部镜像代理不会替换为未经验证的镜像。

全量客户端测试：

```bash
./gradlew :java-client:test
```

完整项目门禁：

```bash
./gradlew check
```

如果 Docker、镜像或网络不可用，应记录具体失败和未执行测试，不得宣称完整测试通过。测试日志和报告位于 Gradle 默认 `java-client/build/` 目录。

## 5. 依赖树与供应链

查看仓库配置解析结果：

```bash
./gradlew :java-client:dependencies --configuration runtimeClasspath
./gradlew :java-client:dependencies --configuration testRuntimeClasspath
./gradlew :java-client:dependencyInsight \
  --configuration runtimeClasspath \
  --dependency bjca-footstone-blasticsearch-rest-client
```

生产 runtime 与 test runtime 必须分别审查。当前源码构建强制闭包事实是：

```text
cn.bjca.footstone.blasticsearch.client:bjca-footstone-blasticsearch-java:7.17.29-nes.patch.1-SNAPSHOT
├── cn.bjca.footstone.blasticsearch.client:bjca-footstone-blasticsearch-rest-client:7.17.29-nes.patch.1-SNAPSHOT
│   └── （排除 commons-logging:commons-logging）
├── cn.bjca.footstone.bpring:bjca-footstone-bpring-jcl:5.3.39-nes.patch.1
├── jakarta.json:jakarta.json-api:2.0.2
└── cn.bjca.footstone.barsson:bjca-footstone-barsson:1.0.5-nes.patch.1-SNAPSHOT
```

Jackson/JSON-B 是可选集成；Testcontainers、JUnit 和 Commons Compress 是测试依赖；构建插件不属于生产 runtime CVE 统计。新增或升级依赖时还要记录来源仓库、最终版本、POM、Gradle metadata、校验信息和许可证，日志不得回显私服凭据。

### 5.0 NES 入口 GAV 专项检查

```bash
./gradlew :java-client:test --tests 'co.elastic.clients.NesGavAlignmentTest'
./gradlew :java-client:publishAllPublicationsToBuildRepository
```

确认 `group`/`artifactId`/`version` 为 NES SNAPSHOT，生成 POM 含 NES Rest Client / JCL / Barsson，且不以官方 `elasticsearch-java` 作为本模块 artifactId。

### 5.3 Rest Client 对齐专项检查

```bash
./gradlew :java-client:test --tests 'co.elastic.clients.transport.rest_client.RestClientAlignmentTest'
./gradlew :java-client:test --tests 'co.elastic.clients.elasticsearch._helpers.bulk.LoggingBridgeTest'
```

确认 runtime 含 NES Rest Client、不含官方 `elasticsearch-rest-client`，且标准 Commons Logging 仍被排除。

### 5.2 JSON-P provider（Barsson）专项检查

```bash
./gradlew :java-client:test --tests 'co.elastic.clients.json.JsonpProviderBridgeTest'
./gradlew :java-client:dependencies --configuration runtimeClasspath
```

确认 runtime 含 `bjca-footstone-barsson`、不含官方 `parsson-1.0.5.jar`，且 `JsonProvider` SPI 唯一。

### 5.1 日志桥接专项检查

```bash
# Maven 消费者依赖树
mvn dependency:tree \
  -Dincludes=cn.bjca.footstone.bpring:bjca-footstone-bpring-jcl,commons-logging:commons-logging,org.springframework:spring-jcl

# 枚举 Log.class 资源（应恰好 1 个，且来自 bjca-footstone-bpring-jcl）
jar tf path/to/bjca-footstone-bpring-jcl-5.3.39-nes.patch.1.jar | grep 'org/apache/commons/logging/Log.class'
```

仓库内契约测试：

```bash
./gradlew :java-client:test --tests 'co.elastic.clients.elasticsearch._helpers.bulk.LoggingBridgeTest'
```

回滚验证：恢复标准 Commons Logging 后，`LoggingBridgeTest` 应因缺少 `org.apache.commons.logging.LogAdapter` 失败。

Bridge 回路与多 provider：检查消费者是否同时存在 `log4j-to-slf4j` 与 Log4j2→SLF4J 反向路径，以及是否有多个 `SLF4JServiceProvider` / binding。库本身不打包 backend。

## 6. POM、Gradle metadata、JAR 与许可证

在本地 Build repository 生成候选元数据（默认无需 `VERSION` 环境变量）：

```bash
./gradlew \
  :java-client:publishAllPublicationsToBuildRepository \
  :java-client:generateLicenseReport
```

检查 `build/repository/cn/bjca/footstone/blasticsearch/client/bjca-footstone-blasticsearch-java/7.17.29-nes.patch.1-SNAPSHOT/` 中的 POM、`.module`、主 JAR、sources 和 Javadoc 制品，并检查：

- groupId、artifactId、version 和 packaging（NES SNAPSHOT）；
- Rest Client 与 JSON-P 强制依赖版本；
- Jackson/JSON-B 不应意外进入默认正式 POM；
- 短期 SNAPSHOT 允许依赖兄弟 SNAPSHOT；非 SNAPSHOT RELEASE 不在本范围；
- JAR 不包含重复的第三方 classes；
- `LICENSE.txt`、`NOTICE.txt`、manifest 和 `build/release/dependencies.csv` 完整。

示例静态查看命令：

```bash
jar tf build/repository/cn/bjca/footstone/blasticsearch/client/bjca-footstone-blasticsearch-java/7.17.29-nes.patch.1-SNAPSHOT/bjca-footstone-blasticsearch-java-7.17.29-nes.patch.1-*-1.jar
sed -n '1,240p' build/repository/cn/bjca/footstone/blasticsearch/client/bjca-footstone-blasticsearch-java/7.17.29-nes.patch.1-SNAPSHOT/*.pom
```

## 7. 生成代码验证

`java-client/src/main/java/co/elastic/clients/elasticsearch/` 绝大多数内容由外部 specification/generator 产生，但 generator 不在本仓库。触及生成区域的后续 change 必须记录：

1. 上游 specification 和 generator 来源；
2. 无法在生成器修复的原因；
3. 补丁重放方式和重新生成覆盖风险；
4. endpoint path/query、请求与响应序列化回归；
5. 重新生成后补丁未丢失、未重复应用的证据。

至少使用 Git diff 限定生成区域，并运行代表性序列化测试和完整编译。不能把“生成文件能编译”作为安全补丁的全部证据。

## 8. 覆盖率

当前构建没有配置 JaCoCo 或其他覆盖率插件，因此不能声称已有自动覆盖率报告。后续新增或修改核心逻辑、复杂算法必须达到 60% 及以上，并在对应 OpenSpec 中：

- 明确选择现有或经批准的覆盖率工具；
- 记录统计范围，避免用生成代码或无关类稀释口径；
- 保存任务命令、报告路径和核心变更行/分支结果；
- 对纯配置、文档或简单模型的豁免记录理由和替代验证。

### 8.1 `replace-commons-logging-with-nes-spring-jcl` 覆盖率豁免

本日志 change **未新增业务逻辑或算法**，仅依赖配置 + `LoggingBridgeTest` 契约。申请 60% 覆盖率豁免，替代证据见 [IMPACT_ANALYSIS.md](IMPACT_ANALYSIS.md) §8：失败测试先行、目标测试、闭包/元数据/重复类检查、Maven 与 Boot 消费者、SCA/手工映射。

未经批准不得只为生成报告引入新的第三方插件。

## 9. 隔离消费者验证

依赖、GAV 或发布变更必须建立仓库外的最小 Maven 与 Gradle 消费者，分别验证：

- 只声明入口 GAV 后能解析、编译和运行；
- Java 8 代表性消费者的字节码与运行兼容；
- Jackson 或 JSON-B mapper 各自可用且依赖清晰；
- runtime tree 没有官方/NES Rest Client 或官方/NES Spring JCL 重复类；
- HTTPS、认证、ping 和一个类型化 request smoke test（或最小 `ElasticsearchClient` 初始化）；
- RELEASE 坐标可以从目标私服解析且不依赖本地缓存或 SNAPSHOT。

### 9.1 本日志 change 已记录结果（2026-08-11）

| 消费者 | 结果 |
|---|---|
| 普通 Maven（JDK 11 / 8） | 唯一 NES JCL；JUL；客户端初始化成功 |
| NES Spring Boot 2.7（JDK 11 / 8） | Boot/Core 来自 NES fork；唯一 NES JCL；SLF4J/Logback |
| 官方 Boot 未治理 | 官方 `spring-jcl:5.3.31` + NES JCL，`Log.class` = 2 |
| 官方 Boot 排除官方 `spring-jcl` | 唯一 NES JCL；SLF4J/Logback 正常 |
| 普通 Gradle 消费者 | **未执行**（用户要求本轮不跑 Gradle） |

### 9.2 Bridge 回路与多 provider（任务 5.6）

| 消费者 | `log4j-to-slf4j` ↔ 反向回路 | 多个 SLF4J provider | 备注 |
|---|---|---|---|
| 普通 Maven（无 backend） | 无（走 JUL） | 无 | `LogAdapter$JavaUtilLog` |
| NES Spring Boot 2.7 | 默认 starter 路径未形成回路 | 默认单一 Logback | `LogAdapter$Slf4jLocationAwareLog` |
| 官方 Boot（排除官方 `spring-jcl` 后） | 同上 | 默认单一 Logback | 未治理时问题是双 JCL，不是 bridge 回路 |
| 普通 Gradle 消费者 | **未执行且 5.2 已取消** | **未执行且 5.2 已取消** | 2026-08-13 用户批准取消 |

**未覆盖的可选 backend（应用责任，库不打包）：**

- 同时引入 `log4j-to-slf4j` 与 Log4j2→SLF4J 反向 bridge；
- 多个 `slf4j-*.jar` binding / `SLF4JServiceProvider`；
- 仅 Log4j2 Core、仅 `slf4j-simple`、自定义 JCL 实现等组合。

库强制闭包保持 backend-neutral：不引入 Logback、Log4j Core 或 SLF4J provider。
## 10. 证据记录

每次实施 change 的交付记录至少包含：

- Git commit/branch 和工作区范围；
- 实际 JDK、Gradle、Docker 和镜像版本；
- 每条命令、退出状态和结果摘要；
- 通过、失败、跳过和未运行项；
- 覆盖率或获批豁免；
- 依赖树、POM/JAR/许可证和消费者结果；
- 剩余风险、回滚方式和文档同步状态。

## 11. 当前限制与未执行范围

维护基线与依赖替换文档仍然有效；以下范围 **不得写成全量通过**：

| 项 | 原因 |
|---|---|
| 普通 Gradle 消费者 | 本 GAV change 以 Maven 本地消费者为准；Gradle 消费者未跑 |
| Testcontainers / ES 7.17.10 集成测试 | Docker 未作为本 change 门禁 |
| 远端私服 deploy / 非 SNAPSHOT RELEASE | 短期不做；未宣称已发布 |
| Makefile / 非 SNAPSHOT RELEASE | Makefile 含本地入口与 `deploy`；非 SNAPSHOT RELEASE 仍属独立 change |

本地 Gradle ZIP 自动发现与缓存预热由 `make setup-gradle` 提供。`test-unit`/`test` 分层与 `make deploy`（`~/.gradle` 私服属性）见上文 Makefile 说明。
