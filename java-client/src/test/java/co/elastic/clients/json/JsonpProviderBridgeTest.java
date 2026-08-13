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

package co.elastic.clients.json;

import co.elastic.clients.util.AllowForbiddenApis;
import jakarta.json.spi.JsonProvider;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.net.URL;
import java.util.Collections;
import java.util.List;

/**
 * 验证默认 JSON-P provider 来自 NES Barsson，且官方 Parsson 不在运行时闭包中。
 */
class JsonpProviderBridgeTest extends Assertions {

    private static final String PROVIDER_SPI = "META-INF/services/jakarta.json.spi.JsonProvider";
    private static final String NES_BARSSON_MARKER = "bjca-footstone-barsson";
    private static final String OFFICIAL_PARSSON_MARKER = "/parsson-1.0.5.jar";

    private static boolean isNesBarssonLocation(String path) {
        return path.contains(NES_BARSSON_MARKER) && path.contains("1.0.5-nes.patch.1");
    }

    @Test
    @AllowForbiddenApis("Testing JsonpUtils.provider() identity")
    public void defaultProviderComesFromNesBarsson() {
        JsonProvider provider = JsonpUtils.provider();
        assertNotNull(provider);
        assertEquals("org.eclipse.parsson.JsonProviderImpl", provider.getClass().getName());

        URL location = provider.getClass().getProtectionDomain().getCodeSource().getLocation();
        assertNotNull(location);
        String path = location.toExternalForm();
        assertTrue(isNesBarssonLocation(path), "JsonProvider 必须来自 NES Barsson JAR，实际: " + path);
        assertFalse(path.contains(OFFICIAL_PARSSON_MARKER), "JsonProvider 不得来自官方 Parsson JAR");
    }

    @Test
    public void exactlyOneJsonProviderSpiResourceFromBarsson() throws Exception {
        List<URL> resources = Collections.list(getClass().getClassLoader().getResources(PROVIDER_SPI));

        assertEquals(1, resources.size(), "运行时必须只有一个 JsonProvider SPI 资源");
        assertTrue(
            isNesBarssonLocation(resources.get(0).toExternalForm()),
            "SPI 资源必须来自 NES Barsson，实际: " + resources.get(0)
        );
    }

    @Test
    public void officialParssonJarIsNotOnClasspath() throws Exception {
        List<URL> providerImpl = Collections.list(
            getClass().getClassLoader().getResources("org/eclipse/parsson/JsonProviderImpl.class")
        );

        assertEquals(1, providerImpl.size(), "JsonProviderImpl 必须唯一");
        String path = providerImpl.get(0).toExternalForm();
        assertTrue(isNesBarssonLocation(path), "实现类必须来自 NES Barsson，实际: " + path);
        assertFalse(path.contains(OFFICIAL_PARSSON_MARKER), "不得残留官方 Parsson");
    }
}
