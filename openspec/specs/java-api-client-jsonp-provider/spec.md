# java-api-client-jsonp-provider Specification

## Purpose
TBD - created by archiving change replace-parsson-with-nes-barsson. Update Purpose after archive.
## Requirements
### Requirement: 默认 JSON-P provider 必须为 NES Barsson
Java API Client SHALL 以正式 `api` 依赖引入 `cn.bjca.footstone.barsson:bjca-footstone-barsson` 精确版本，并 MUST NOT 在默认生产闭包中保留 `org.eclipse.parsson:parsson`。`jakarta.json:jakarta.json-api` MUST 继续作为公共 API 依赖保留。

#### Scenario: 解析仓库运行时依赖
- **WHEN** 解析 `java-client` 的 `runtimeClasspath`
- **THEN** 依赖树 MUST 包含精确 NES Barsson 制品，并 MUST NOT 包含官方 `org.eclipse.parsson:parsson`

#### Scenario: 生成发布元数据
- **WHEN** 生成本地 Maven POM 与 Gradle metadata
- **THEN** 元数据 MUST 将 NES Barsson 声明为 compile/runtime 依赖，且 MUST NOT 将官方 Parsson 声明为默认依赖

### Requirement: JSON-P SPI 必须由 Barsson 提供且保持 package 兼容
运行时 `jakarta.json.spi.JsonProvider` 发现 MUST 解析到 NES Barsson 实现；Java 技术 package MUST 保持 `org.eclipse.parsson.*` 与 `jakarta.json.*` 兼容，且本 change MUST NOT 为替换 provider 而修改公共客户端 API。

#### Scenario: 加载默认 JsonProvider
- **WHEN** 测试或消费者通过项目默认路径获取 `JsonProvider`
- **THEN** provider 实现 MUST 来自 `bjca-footstone-barsson` JAR，初始化 MUST NOT 抛出 linkage error

#### Scenario: 官方与 NES provider 同时存在
- **WHEN** classpath 同时包含官方 Parsson 与 NES Barsson
- **THEN** 该配置 MUST 视为不受支持；验证与文档 MUST 要求默认闭包仅保留 NES 提供者

### Requirement: Barsson 供应链与版本边界必须可审计
项目 MUST 记录所用 Barsson 精确 GAV、checksum、许可证、Java 8 兼容证据和 SNAPSHOT/RELEASE 状态。若 apply 时仅有 `1.0.5-nes.patch.1-SNAPSHOT`，文档 MUST 明确其为开发制品；一旦改用 `1.0.5-nes.patch.1` RELEASE，MUST 重新核对远端 checksum。GAV 重命名 MUST NOT 单独作为漏洞修复证据。

#### Scenario: 使用 SNAPSHOT 开发制品
- **WHEN** 当前私服仅能解析 `bjca-footstone-barsson:1.0.5-nes.patch.1-SNAPSHOT`
- **THEN** 交付文档 MUST 标明 SNAPSHOT 边界，并 MUST NOT 宣称对应 RELEASE 已发布

#### Scenario: SCA 或手工安全映射
- **WHEN** 扫描器无法识别内部 Barsson GAV
- **THEN** 漏洞报告 MUST 按 Parsson/Barsson 源码与公告完成手工映射，不得因零匹配自动判定安全

### Requirement: 私服解析不得扩大到无关 group 或泄露凭据
根构建若需解析 `cn.bjca.footstone.barsson`，MUST 通过外部 Gradle properties 配置受限依赖仓库，并 MUST 将该仓库过滤限制为必要 group。项目文件与构建日志 MUST NOT 包含私服地址或凭据实际值。

#### Scenario: 解析 Barsson 依赖
- **WHEN** Gradle 解析 `bjca-footstone-barsson`
- **THEN** 必须经由受限仓库获得，且该仓库 MUST NOT 被用于任意 Central 坐标回源污染

