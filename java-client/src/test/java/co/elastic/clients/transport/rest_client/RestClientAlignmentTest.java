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

package co.elastic.clients.transport.rest_client;

import org.elasticsearch.client.RestClient;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.net.URL;
import java.util.Collections;
import java.util.List;

/**
 * 验证默认 Low Level REST Client 来自 NES 制品，且官方 Rest Client 不在运行时闭包中。
 */
class RestClientAlignmentTest extends Assertions {

    private static final String REST_CLIENT_CLASS = "org/elasticsearch/client/RestClient.class";
    private static final String NES_REST_CLIENT_MARKER = "bjca-footstone-blasticsearch-rest-client";
    private static final String OFFICIAL_REST_CLIENT_MARKER = "/elasticsearch-rest-client-";

    private static boolean isNesRestClientLocation(String path) {
        return path.contains(NES_REST_CLIENT_MARKER) && path.contains("7.17.29-nes.patch.1");
    }

    private static boolean isOfficialRestClientLocation(String path) {
        return path.contains(OFFICIAL_REST_CLIENT_MARKER)
            && !path.contains(NES_REST_CLIENT_MARKER)
            && path.contains("elasticsearch-rest-client-7.17.");
    }

    @Test
    public void restClientImplementationComesFromNesArtifact() {
        URL location = RestClient.class.getProtectionDomain().getCodeSource().getLocation();
        assertNotNull(location);
        String path = location.toExternalForm();
        assertTrue(isNesRestClientLocation(path), "RestClient 必须来自 NES Rest Client JAR，实际: " + path);
        assertFalse(isOfficialRestClientLocation(path), "RestClient 不得来自官方 Rest Client JAR");
    }

    @Test
    public void exactlyOneRestClientClassResourceFromNes() throws Exception {
        List<URL> resources = Collections.list(getClass().getClassLoader().getResources(REST_CLIENT_CLASS));
        assertEquals(1, resources.size(), "运行时必须只有一个 RestClient.class");
        assertTrue(
            isNesRestClientLocation(resources.get(0).toExternalForm()),
            "RestClient.class 必须来自 NES 制品，实际: " + resources.get(0)
        );
    }

    @Test
    public void restClientTransportClassLoads() {
        assertDoesNotThrow(() -> Class.forName(
            RestClientTransport.class.getName(),
            true,
            RestClientTransport.class.getClassLoader()
        ));
    }
}
