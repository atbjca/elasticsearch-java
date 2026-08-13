## Context

当前 `java-client/build.gradle.kts` 以 `api("org.eclipse.parsson:parsson:1.0.5")` 提供默认 JSON-P provider，同时保留 `jakarta.json:jakarta.json-api:2.0.1`。客户端源码通过 `jakarta.json.*` 与 `JsonpUtils.provider()` 使用 SPI，不直接依赖 Parsson 公共业务 API。

NES 仓库 `/Volumes/LIBIAO_HY/dev/GitHub/nes/parsson-1.0.5` 已将核心 provider 发布为：

```text
cn.bjca.footstone.barsson:bjca-footstone-barsson:1.0.5-nes.patch.1-SNAPSHOT
```

本地 `~/.m2` 与兄弟仓库文档均表明该 SNAPSHOT 已 deploy；计划 RELEASE `1.0.5-nes.patch.1` 在文档中仍标为尚未发布。用户确认四个相关仓库已完成改造且允许只读引用；本 change 不得修改外部仓库。

根构建已通过外部 Gradle properties + `exclusiveContent` 解析 `cn.bjca.footstone.bpring`。引入 Barsson 需要把过滤 group 扩展到 `cn.bjca.footstone.barsson`，仍禁止提交私服地址/凭据。

本 change 位于已归档的维护基线与日志桥接之后，范围仅限 JSON-P provider 替换。

## Goals / Non-Goals

**Goals:**

- 默认生产闭包使用 NES Barsson 替代官方 Parsson。
- 保持 `jakarta.json-api`、Java package、公共 API 与 SPI 行为兼容。
- 以 TDD 证明 provider 身份、官方 Parsson 退出闭包、POM/metadata 正确。
- 明确 SNAPSHOT/RELEASE 边界与供应链/SCA 手工映射要求。
- 同步相关文档，为后续 Rest Client 对齐留下清晰边界。

**Non-Goals:**

- 不修改 `parsson-1.0.5`、elasticsearch-7.17、spring-security、spring-retry 仓库。
- 不引入 `barsson-media`、聚合 `jakarta-json`、dist，除非验证证明必需。
- 不实施 Rest Client 对齐、本仓库 NES GAV、Makefile。
- 不把 SNAPSHOT 伪装成已发布 RELEASE。
- 不改 Jackson/JSON-B 可选集成策略（除文档中提及 provider 边界）。

## Decisions

### D1：精确替换核心 provider 坐标

用 `api("cn.bjca.footstone.barsson:bjca-footstone-barsson:1.0.5-nes.patch.1-SNAPSHOT")` 替换 `org.eclipse.parsson:parsson:1.0.5`。

只替换核心 provider，因为本仓库只需要默认 JSON-P SPI；media/聚合制品会扩大闭包与重复类风险。若 apply 时确认 RELEASE 已存在，经用户确认后改钉 RELEASE。

### D2：保留 jakarta.json-api，不改业务源码

继续声明官方 `jakarta.json-api:2.0.1`。Barsson 仍实现同一 SPI，源码 import 无需改为内部包。避免无收益的 API 重写。

### D3：扩展 exclusiveContent 至 barsson group

在现有私服受限仓库 filter 中增加 `includeGroup("cn.bjca.footstone.barsson")`（或等价精确过滤），不新建第二个开放 Maven 仓库，不提交凭据。

### D4：TDD 验证 provider 身份而非仅 GAV 名称

先增加失败测试：断言 runtime 不存在官方 Parsson JAR、`JsonProvider` 来自 Barsson、相关 SPI 资源唯一。旧官方 Parsson 闭包下按预期失败，替换后通过。可辅以既有 JSON 定向测试。

### D5：SNAPSHOT 可进入本 change，但文档必须标边界

因用户已完成 Barsson `make deploy` 且 RELEASE 文档仍未宣称上传，本设计默认使用 SNAPSHOT 以便打通依赖闭环。交付物必须显著标注开发制品；生产升级到 RELEASE 需后续确认或独立小变更。

### D6：覆盖率豁免

纯依赖配置 + 契约测试，无新业务算法，申请 60% 覆盖率豁免；以 TDD、闭包、元数据、SPI 与文档作为替代证据。

## Risks / Trade-offs

- [SNAPSHOT 可变] → 文档标边界；checksum 变化时停止并重批；优先在可用时切 RELEASE。
- [官方/NES 重复类] → 默认闭包禁止官方 Parsson；消费者文档禁止混用。
- [扫描器不识别内部 GAV] → 手工映射 Parsson/Barsson 公告；禁止零匹配即安全。
- [Gradle 私服过滤过宽] → 仅增加 barsson group，不开放任意 group。
- [与后续 Rest Client 日志策略交互] → 本 change 不改 JCL；Rest Client 对齐另案，推荐继续 exclude commons-logging + NES JCL。

## Migration Plan

1. 记录当前官方 Parsson 基线与 Barsson 远端/本地元数据。
2. 先写失败测试，再改依赖与仓库过滤。
3. 验证 runtime、SPI、POM/metadata、Java 8、文档。
4. 回滚：恢复 `org.eclipse.parsson:parsson:1.0.5` 并撤销 barsson group 过滤（若不再需要）。

## Open Questions

- ~~apply 开始时私服是否已有 `1.0.5-nes.patch.1` RELEASE？~~ **已确认：无本地/文档 RELEASE；使用 SNAPSHOT。**
- ~~是否禁止 Gradle？~~ **本轮允许；已用 JDK 11 Wrapper 完成契约与 JSON 定向测试。**
- Barsson RELEASE 发布后是否立即改钉：待用户决定。
