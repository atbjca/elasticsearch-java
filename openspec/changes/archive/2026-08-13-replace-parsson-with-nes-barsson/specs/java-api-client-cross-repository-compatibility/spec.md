## ADDED Requirements

### Requirement: 必须记录与 Parsson/Barsson 仓库的坐标边界
本仓库 SHALL 将 `/Volumes/LIBIAO_HY/dev/GitHub/nes/parsson-1.0.5` 视为 NES Barsson 制品来源，并 MUST 在跨仓库文档中记录官方 `org.eclipse.parsson:parsson` 与 NES `cn.bjca.footstone.barsson:bjca-footstone-barsson` 的映射、当前 SNAPSHOT/RELEASE 状态，以及不得同时混用两套 provider JAR。本 change MUST NOT 修改该外部仓库。

#### Scenario: 查阅跨仓库兼容说明
- **WHEN** 用户查看 JSON-P provider 来源
- **THEN** 文档 MUST 指向 Barsson 仓库/坐标，并 MUST 标明所用版本是否仍为 SNAPSHOT

#### Scenario: 准备后续 Rest Client 对齐
- **WHEN** 规划 Low Level REST Client NES 对齐
- **THEN** 文档 MUST 将其保留为独立 change，不得与本次 Barsson 替换混为一个未审批范围
