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

package co.elastic.clients.elasticsearch._helpers.bulk;

import org.apache.commons.logging.LogFactory;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.net.URL;
import java.util.Collections;
import java.util.List;

class LoggingBridgeTest extends Assertions {

    private static final String JCL_API_RESOURCE = "org/apache/commons/logging/Log.class";
    private static final String NES_SPRING_JCL_JAR = "bjca-footstone-bpring-jcl-5.3.39-nes.patch.1.jar";

    @Test
    public void springJclImplementationIsActive() throws Exception {
        Class<?> logAdapter = Class.forName("org.apache.commons.logging.LogAdapter");
        URL implementationLocation = logAdapter.getProtectionDomain().getCodeSource().getLocation();

        assertNotNull(implementationLocation);
        assertTrue(implementationLocation.toExternalForm().contains(NES_SPRING_JCL_JAR));
    }

    @Test
    public void commonJclEntryPointsInitialize() {
        assertDoesNotThrow(() -> LogFactory.getLog(LoggingBridgeTest.class));
        assertDoesNotThrow(() -> Class.forName(
            BulkIngester.class.getName(),
            true,
            BulkIngester.class.getClassLoader()
        ));
    }

    @Test
    public void exactlyOneJclApiResourceIsVisible() throws Exception {
        List<URL> resources = Collections.list(getClass().getClassLoader().getResources(JCL_API_RESOURCE));

        assertEquals(1, resources.size(), "运行时必须只有一个 JCL API 提供者");
        assertTrue(resources.get(0).toExternalForm().contains(NES_SPRING_JCL_JAR));
    }
}
