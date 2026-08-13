# Elasticsearch Java API Client 快速入门（NES SNAPSHOT）

## 1. 当前可用版本

当前维护入口为 NES 开发 SNAPSHOT：

```text
cn.bjca.footstone.blasticsearch.client:bjca-footstone-blasticsearch-java:7.17.29-nes.patch.1-SNAPSHOT
└── cn.bjca.footstone.blasticsearch.client:bjca-footstone-blasticsearch-rest-client:7.17.29-nes.patch.1-SNAPSHOT
```

Java package 仍为 `co.elastic.clients.*`（import 不变）。运行客户端至少需要 Java 8；本仓库维护构建以 JDK 11 为基线。短期不发布非 SNAPSHOT `7.17.29-nes.patch.1`。

官方对照：`co.elastic.clients:elasticsearch-java:7.17.29`（勿与 NES 入口混用）。

## 2. 添加依赖

### Maven

```xml
<dependencies>
  <dependency>
    <groupId>cn.bjca.footstone.blasticsearch.client</groupId>
    <artifactId>bjca-footstone-blasticsearch-java</artifactId>
    <version>7.17.29-nes.patch.1-SNAPSHOT</version>
  </dependency>

  <!-- Jackson 是可选 mapper，不包含在默认 POM 中。 -->
  <dependency>
    <groupId>com.fasterxml.jackson.core</groupId>
    <artifactId>jackson-databind</artifactId>
    <version>2.17.0</version>
  </dependency>
</dependencies>
```

### Gradle Kotlin DSL

```kotlin
dependencies {
    implementation("cn.bjca.footstone.blasticsearch.client:bjca-footstone-blasticsearch-java:7.17.29-nes.patch.1-SNAPSHOT")
    // Jackson 是可选 mapper，消费者必须显式选择版本。
    implementation("com.fasterxml.jackson.core:jackson-databind:2.17.0")
}
```

Jackson 2.17.0 是当前仓库的兼容基线，但存在配置敏感的暂缓 CVE，生产使用前必须阅读 [漏洞报告](VULNERABILITY_REPORT.md)。如果应用不需要 Jackson POJO data binding，可选择 JSON-B；此时需显式加入 `jakarta.json.bind-api` 和 JSON-B provider，并使用 `JsonbJsonpMapper`。

当前源码构建还会通过 NES 入口传递：

```text
cn.bjca.footstone.bpring:bjca-footstone-bpring-jcl:5.3.39-nes.patch.1
cn.bjca.footstone.barsson:bjca-footstone-barsson:1.0.5-nes.patch.1-SNAPSHOT
```

前者是 NES Spring JCL（替代标准 Commons Logging，backend-neutral，默认 JUL）。后者是 NES Barsson（Parsson 衍生 JSON-P provider，package 仍为 `org.eclipse.parsson.*`）。Barsson 当前为 SNAPSHOT。`jakarta.json-api` 现为 `2.0.2`。不要同时引入官方 `org.eclipse.parsson:parsson` 或官方 `elasticsearch-java`。

## 2.1 日志路径速查

| 场景 | 结果 | 必要动作 |
|---|---|---|
| 普通 Java，无 SLF4J/Log4j2 | JUL（`LogAdapter$JavaUtilLog`） | 无 |
| NES Spring Boot 2.7 | 默认 SLF4J + Logback | 使用 NES Boot BOM / 映射即可 |
| 自选 Log4j2 或 SLF4J | 由应用提供 API/实现 | **禁止** `log4j-to-slf4j` 与反向 bridge 同时构成回路 |
| 官方 Spring Boot 2.7 | 官方 `spring-jcl` 与 NES JCL 会双 JAR | **必须**排除或替换 `org.springframework:spring-jcl` |

官方 Boot 排除示例见 [用户手册 §13.3](USER_MANUAL.md)。下面 Maven 片段只展示意图：排除官方 `spring-jcl`，保留由 NES 入口传入的 NES Spring JCL。

```xml
<dependency>
  <groupId>org.springframework.boot</groupId>
  <artifactId>spring-boot-starter</artifactId>
  <exclusions>
    <exclusion>
      <groupId>org.springframework</groupId>
      <artifactId>spring-jcl</artifactId>
    </exclusion>
  </exclusions>
</dependency>
```

**不要**把官方 `org.springframework:spring-jcl` 与 `bjca-footstone-bpring-jcl` 同时留在 classpath。

## 3. 安全地创建客户端

下面示例从环境变量读取 endpoint 和凭据，并使用应用已创建的受信任 `SSLContext`。不要在源码、日志或命令行参数中写入密码。

```java
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.json.jackson.JacksonJsonpMapper;
import co.elastic.clients.transport.rest_client.RestClientTransport;
import java.time.Duration;
import javax.net.ssl.SSLContext;
import org.apache.http.HttpHost;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.CredentialsProvider;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.elasticsearch.client.RestClient;

String host = System.getenv("ES_HOST");
int port = Integer.parseInt(System.getenv().getOrDefault("ES_PORT", "9200"));
String username = System.getenv("ES_USERNAME");
String password = System.getenv("ES_PASSWORD");
SSLContext sslContext = createSslContextFromTrustedCa();

CredentialsProvider credentials = new BasicCredentialsProvider();
credentials.setCredentials(
    AuthScope.ANY,
    new UsernamePasswordCredentials(username, password)
);

RestClient restClient = RestClient.builder(new HttpHost(host, port, "https"))
    .setHttpClientConfigCallback(http -> http
        .setSSLContext(sslContext)
        .setDefaultCredentialsProvider(credentials)
        .setMaxConnTotal(50)
        .setMaxConnPerRoute(25)
    )
    .setRequestConfigCallback(request -> request
        .setConnectTimeout((int) Duration.ofSeconds(5).toMillis())
        .setSocketTimeout((int) Duration.ofSeconds(30).toMillis())
        .setConnectionRequestTimeout((int) Duration.ofSeconds(5).toMillis())
    )
    .build();

RestClientTransport transport = new RestClientTransport(
    restClient,
    new JacksonJsonpMapper()
);
ElasticsearchClient client = new ElasticsearchClient(transport);
```

`createSslContextFromTrustedCa()` 由应用使用企业 CA 或集群 CA 实现。必须保留 hostname verification；禁止使用 trust-all `TrustManager` 或关闭证书校验。

## 4. 发起请求并关闭

```java
try {
    boolean available = client.ping().value();
    if (!available) {
        throw new IllegalStateException("Elasticsearch endpoint is unavailable");
    }

    client.search(search -> search
        .index("products")
        .query(query -> query
            .term(term -> term.field("name").value("bicycle"))
        ),
        Product.class
    );
} finally {
    // 关闭 API Client 会关闭 transport 和底层连接池。
    client.close();
}
```

客户端和底层连接池应在应用生命周期内复用，不要为每个请求重复创建。异步调用应使用同一 transport 创建 `ElasticsearchAsyncClient`，并对并发量、超时和回调异常设置边界。

## 5. 核对依赖树

Maven 消费者：

```bash
mvn dependency:tree \
  -Dincludes=cn.bjca.footstone.blasticsearch.client:bjca-footstone-blasticsearch-java,cn.bjca.footstone.blasticsearch.client:bjca-footstone-blasticsearch-rest-client,cn.bjca.footstone.bpring:bjca-footstone-bpring-jcl,cn.bjca.footstone.barsson:bjca-footstone-barsson,commons-logging:commons-logging,org.springframework:spring-jcl,org.elasticsearch.client:elasticsearch-rest-client,co.elastic.clients:elasticsearch-java,com.fasterxml.jackson.core
```

Gradle 消费者：

```bash
./gradlew dependencies --configuration runtimeClasspath
```

确认：

- 只出现一套 NES Java API Client 入口、一套 Low Level REST Client；
- 当前源码构建闭包含 NES Rest Client 与 NES Spring JCL，**不含**官方 `elasticsearch-rest-client` 与 `commons-logging:commons-logging`；
- 官方 Boot 场景下不得同时出现官方 `spring-jcl` 与 NES JCL；
- 当前入口为 `bjca-footstone-blasticsearch-java:7.17.29-nes.patch.1-SNAPSHOT`，底层为 NES Rest Client 同线 SNAPSHOT；不得与官方 `elasticsearch-java` 混用。

## 6. 坐标映射

见 [GAV_MAPPING.md](GAV_MAPPING.md)。非 SNAPSHOT `7.17.29-nes.patch.1` **未发布**。

## 7. 后续阅读

- [用户手册](USER_MANUAL.md)
- [组件清单](COMPONENTS.md)
- [跨仓库兼容说明](CROSS_REPOSITORY_COMPATIBILITY.md)
- [漏洞报告](VULNERABILITY_REPORT.md)
- [构建与测试](TESTING.md)

本仓库提供 `make help` 本地构建入口、`make setup-gradle` 预热，以及 `make deploy` 发布 SNAPSHOT 到私服（属性见 [TESTING.md](TESTING.md)）。非 SNAPSHOT RELEASE 属后续独立 change。
