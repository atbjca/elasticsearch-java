# NES Rest Client 对齐影响分析

> Change：`align-nes-rest-client`  
> 分析日期：2026-08-13

## 1. 变更摘要

将底层 Low Level REST Client 从官方：

```text
org.elasticsearch.client:elasticsearch-rest-client:7.17.18
```

替换为：

```text
cn.bjca.footstone.blasticsearch.client:
bjca-footstone-blasticsearch-rest-client:
7.17.29-nes.patch.1-SNAPSHOT
```

并继续 **策略 A**：排除 `commons-logging`，保留 NES Spring JCL。根构建增加 `cn.bjca.footstone.blasticsearch.client` 私服 group 过滤。

## 2. 验证摘要

- TDD：`RestClientAlignmentTest` 在旧官方闭包下失败，替换后通过。
- `LoggingBridgeTest`、`JsonpProviderBridgeTest`、`rest_client.*` 定向测试通过（JDK 11）。
- runtime：NES Rest Client unique SNAPSHOT `…-20260813.014446-1`；含 `slf4j-api:1.7.36`；**无**官方 Rest Client；**无**标准 Commons Logging；NES JCL 仍在。
- 发布候选 POM 含 NES Rest Client、commons-logging exclusion、NES JCL。
- class major 52；本地 JAR SHA-256：`e355414f9e7c330b9364ad422bea85a0c62cabd0b243224df334df3af13193c7`。
- Testcontainers / Docker 未跑；不得宣称全量集成通过。
- 覆盖率：纯依赖配置，申请 60% 豁免。

## 3. 剩余风险

- SNAPSHOT 可变；Rest Client / Barsson RELEASE 均未钉死。
- 兄弟仓库文档要求保留 commons-logging；本仓库以策略 A 实测通过，若后续兄弟 POM 变化需重验。
- 传递 `slf4j-api` 但不带 provider；应用需自行提供日志实现（若需要）。
- 7.17.18→7.17.29 行为差异未做全量 Docker 回归。

## 4. 回滚

恢复官方 `elasticsearch-rest-client:7.17.18` + exclusion，按需撤销 blasticsearch group 过滤，调整/移除 `RestClientAlignmentTest`。

## 5. 后续

1. Rest Client / Barsson RELEASE 改钉。  
2. 本仓库 NES GAV。  
3. Makefile。
