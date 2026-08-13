# NES Java API Client GAV 映射

> 事实日期：2026-08-13  
> 相关 OpenSpec：`adopt-nes-java-api-client-gav`

## 当前开发坐标（可解析 SNAPSHOT）

```text
cn.bjca.footstone.blasticsearch.client:
bjca-footstone-blasticsearch-java:
7.17.29-nes.patch.1-SNAPSHOT
```

Java package / import 仍为 `co.elastic.clients.*`。短期不发布非 SNAPSHOT；计划 RELEASE `7.17.29-nes.patch.1` **尚未发布**，不得当作可解析坐标。

## 官方对照（仅迁移）

| 角色 | 官方 GAV | NES GAV（当前 SNAPSHOT） |
|---|---|---|
| Java API Client 入口 | `co.elastic.clients:elasticsearch-java:7.17.29` | `cn.bjca.footstone.blasticsearch.client:bjca-footstone-blasticsearch-java:7.17.29-nes.patch.1-SNAPSHOT` |
| Low Level REST Client | `org.elasticsearch.client:elasticsearch-rest-client:7.17.18` | `cn.bjca.footstone.blasticsearch.client:bjca-footstone-blasticsearch-rest-client:7.17.29-nes.patch.1-SNAPSHOT` |
| JSON-P provider | `org.eclipse.parsson:parsson:1.0.5` | `cn.bjca.footstone.barsson:bjca-footstone-barsson:1.0.5-nes.patch.1-SNAPSHOT` |
| JCL | `commons-logging:commons-logging` | `cn.bjca.footstone.bpring:bjca-footstone-bpring-jcl:5.3.39-nes.patch.1` |

## 闭环

```text
bjca-footstone-blasticsearch-java:7.17.29-nes.patch.1-SNAPSHOT
├── bjca-footstone-blasticsearch-rest-client:7.17.29-nes.patch.1-SNAPSHOT
│   └── （排除 commons-logging）
├── bjca-footstone-bpring-jcl:5.3.39-nes.patch.1
├── jakarta.json-api:2.0.2
└── bjca-footstone-barsson:1.0.5-nes.patch.1-SNAPSHOT
```

禁止同时引入官方与 NES 的 Java API Client、Rest Client 或 Parsson/Barsson。

## 本地验证产物示例

- 路径：`build/repository/cn/bjca/footstone/blasticsearch/client/bjca-footstone-blasticsearch-java/7.17.29-nes.patch.1-SNAPSHOT/`
- unique SNAPSHOT 时间戳示例：`20260813.025649-1`
- 主 JAR SHA-256（该 unique）：`64f8dc0741419bd786aaa043ea34738c940545da349ec264c8914641dd04cb33`
