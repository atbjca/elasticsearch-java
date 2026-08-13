/*
 * Licensed to Elasticsearch B.V. under one or more contributor
 * license agreements. See the NOTICE file distributed with
 * this work for additional information regarding copyright
 * ownership. Elasticsearch B.V. licenses this file to you under
 * the Apache License, Version 2.0 (the "License"); you may
 * not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied.  See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */

package co.elastic.clients;

import org.elasticsearch.client.RestClient;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.List;
import java.util.Properties;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 验证本仓库默认发布坐标为 NES Java API Client SNAPSHOT，且底层闭包仍为 NES 制品。
 */
class NesGavAlignmentTest extends Assertions {

    private static final String EXPECTED_GROUP = "cn.bjca.footstone.blasticsearch.client";
    private static final String EXPECTED_ARTIFACT = "bjca-footstone-blasticsearch-java";
    private static final String EXPECTED_VERSION = "7.17.29-nes.patch.1-SNAPSHOT";

    @Test
    public void projectCoordinatesAreNesSnapshot() {
        assertEquals(EXPECTED_GROUP, System.getProperty("nes.project.group"), "project group");
        assertEquals(EXPECTED_ARTIFACT, System.getProperty("nes.project.artifactId"), "project artifactId");
        assertEquals(EXPECTED_VERSION, System.getProperty("nes.project.version"), "project version");
    }

    @Test
    public void versionPropertiesMatchesNesSnapshot() throws Exception {
        Properties props = new Properties();
        try (InputStream in = getClass().getResourceAsStream("/co/elastic/clients/version.properties")) {
            assertNotNull(in, "classpath 必须包含 version.properties");
            props.load(in);
        }
        assertEquals(EXPECTED_VERSION, props.getProperty("version"), "version.properties 必须为 NES SNAPSHOT");
    }

    @Test
    public void generatedPomDeclaresNesCoordinatesAndClosure() throws Exception {
        Path pom = findGeneratedPom();
        assertTrue(Files.isRegularFile(pom), "必须存在 generatePomFileForMavenPublication 产物: " + pom);
        String text = new String(Files.readAllBytes(pom), StandardCharsets.UTF_8);

        assertTrue(text.contains("<groupId>" + EXPECTED_GROUP + "</groupId>"), "POM groupId");
        assertTrue(text.contains("<artifactId>" + EXPECTED_ARTIFACT + "</artifactId>"), "POM artifactId");
        assertTrue(text.contains("<version>" + EXPECTED_VERSION + "</version>"), "POM version");
        assertTrue(
            text.contains("bjca-footstone-blasticsearch-rest-client"),
            "POM 必须依赖 NES Rest Client"
        );
        assertTrue(text.contains("bjca-footstone-bpring-jcl"), "POM 必须依赖 NES JCL");
        assertTrue(text.contains("bjca-footstone-barsson"), "POM 必须依赖 NES Barsson");
        assertFalse(
            text.contains("<artifactId>elasticsearch-rest-client</artifactId>"),
            "POM 不得声明官方 Rest Client"
        );
        assertFalse(
            text.contains("<artifactId>parsson</artifactId>"),
            "POM 不得声明官方 Parsson"
        );
        assertFalse(
            text.contains("<artifactId>elasticsearch-java</artifactId>"),
            "POM 不得再以官方 elasticsearch-java 作为本模块 artifactId"
        );
    }

    @Test
    public void runtimeStillUsesNesRestClientOnly() throws Exception {
        URL location = RestClient.class.getProtectionDomain().getCodeSource().getLocation();
        assertNotNull(location);
        String path = location.toExternalForm();
        assertTrue(path.contains("bjca-footstone-blasticsearch-rest-client"), "RestClient 必须来自 NES JAR: " + path);
        assertFalse(path.contains("/elasticsearch-rest-client-"), "不得使用官方 Rest Client JAR");

        List<URL> resources = Collections.list(
            getClass().getClassLoader().getResources("org/elasticsearch/client/RestClient.class")
        );
        assertEquals(1, resources.size(), "RestClient.class 必须唯一");
    }

    private static Path findGeneratedPom() {
        // Gradle :java-client:test 的 cwd 通常是 java-client/
        Path local = Paths.get("build/publications/maven/pom-default.xml");
        if (Files.isRegularFile(local)) {
            return local;
        }
        Path fromRoot = Paths.get("java-client/build/publications/maven/pom-default.xml");
        if (Files.isRegularFile(fromRoot)) {
            return fromRoot;
        }
        // 回退：在常见相对根下搜索一次
        try (Stream<Path> walk = Files.walk(Paths.get("."), 6)) {
            List<Path> hits = walk
                .filter(p -> p.endsWith("publications/maven/pom-default.xml"))
                .collect(Collectors.toList());
            if (!hits.isEmpty()) {
                return hits.get(0);
            }
        } catch (Exception ignored) {
            // fall through
        }
        return local;
    }
}
