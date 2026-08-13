# GHSA-r7wm-3cxj-wff9：Jackson 异步解析器分块数字限制绕过

> 状态：`⬜免疫`  
> 依赖类别：可选 Jackson 集成  
> 公告类型：无 CVE 编号的 GitHub Security Advisory  
> 最后评估：2026-08-10

## 1. 基本信息

| 字段 | 内容 |
|---|---|
| 公告 | `GHSA-r7wm-3cxj-wff9` |
| 组件 | `com.fasterxml.jackson.core:jackson-core:2.17.0` |
| CVE | 未分配，不计入 CVE 数量 |
| CVSS | 4.0，8.7 High，`CVSS:4.0/AV:N/AC:L/AT:N/PR:N/UI:N/VC:N/VI:N/VA:H/SC:N/SI:N/SA:N` |
| 扫描器受影响范围 | `< 2.18.8` |
| 修复版本 | 2.18.8 |
| 本项目状态 | `⬜免疫` |

## 2. 依赖路径与启用条件

```text
下游应用（显式选择 Jackson）
├── co.elastic.clients:elasticsearch-java:7.17.29
└── com.fasterxml.jackson.core:jackson-core:2.17.0
    └── non-blocking / async parser（本客户端未使用）
```

该公告是 GHSA-72hv-8253-57qq 修复不完整后的后续问题，要求攻击者把超长数字拆分到多个 async input chunk。

## 3. 漏洞与触发条件

non-blocking parser 在分块累积数字时仍可绕过 `maxNumberLength`，导致高内存或 CPU 消耗。执行位置是启用异步 parser 的消费者 JVM。

## 4. Java API Client 暴露面

当前 `JacksonJsonProvider` 只基于 `Reader`/`InputStream` 创建同步 parser，不创建 non-blocking parser，也不向 Jackson async feeder 分批喂入 transport 数据。因此分块触发路径不可达。

## 5. 本项目判定

**状态：`⬜免疫`**

Jackson Core 2.17.0 在公告版本范围内，但受影响 parser 类型不在本项目执行路径。若下游应用直接使用 Jackson async API，该风险属于其自有代码路径，不能沿用本结论。

## 6. 应对措施与剩余风险

- 不在当前 mapper/provider 中启用 non-blocking parser。
- 后续 Jackson 升级评估应同时覆盖本公告和其前序公告，目标版本至少包含 2.18.8 修复。
- parser 类型、transport 分块方式或 Jackson 版本变化时重新评估。

## 7. 验证证据

- Grype DB 2026-08-09 将 Jackson Core 2.17.0 匹配到本公告。
- `JacksonJsonProvider` 使用同步 `JsonFactory#createParser`。
- 源码检索未发现 non-blocking parser 和 async feeder API。
- 未执行分块 PoC；当前代码没有受影响入口。

## 8. 参考来源

- https://github.com/FasterXML/jackson-core/security/advisories/GHSA-r7wm-3cxj-wff9
- https://github.com/FasterXML/jackson-core/pull/1611
- https://github.com/FasterXML/jackson-core/commit/050b429804dce2a7e08f0be1b0b4c3d040fdb9cd

检索日期：2026-08-10。
