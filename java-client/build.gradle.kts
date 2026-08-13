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

import com.github.jk1.license.ProjectData
import com.github.jk1.license.render.ReportRenderer
import com.github.jk1.license.render.LicenseDataCollector
import java.io.FileWriter

plugins {
    java
    `java-library`
    `maven-publish`
    publishing
    checkstyle
    signing
    id("com.github.jk1.dependency-license-report") version "2.2"
    id("de.thetaphi.forbiddenapis") version "3.4"
}

checkstyle {
    toolVersion = "10.16.0"
}

java {
    targetCompatibility = JavaVersion.VERSION_1_8
    sourceCompatibility = JavaVersion.VERSION_1_8

    withJavadocJar()
    withSourcesJar()
}

forbiddenApis {
    signaturesFiles = files(File(rootProject.projectDir, "config/forbidden-apis.txt"))
    suppressAnnotations = setOf("co.elastic.clients.util.AllowForbiddenApis")
}

tasks.compileJava {
    options.release.set(8)
}

tasks.forbiddenApisMain {
    bundledSignatures = setOf("jdk-system-out")
}

tasks.getByName<ProcessResources>("processResources") {
    // Only process main source-set resources (test files are large)
    expand(
        "version" to version,
        "git_revision" to (if (rootProject.extra.has("gitHashFull")) rootProject.extra["gitHashFull"] else "unknown")
    )
}

tasks.withType<Test> {
    useJUnitPlatform()
}

tasks.withType<Jar> {
    doFirst {
        if (rootProject.extra.has("gitHashFull")) {
            val jar = this as Jar
            jar.manifest.attributes["X-Git-Revision"] = rootProject.extra["gitHashFull"]
            jar.manifest.attributes["X-Git-Commit-Time"] = rootProject .extra["gitCommitTime"]
        } else {
            throw GradleException("No git information available")
        }
    }

    manifest {
        attributes["Implementation-Title"] = "Elasticsearch Java client"
        attributes["Implementation-Vendor"] = "Elastic"
        attributes["Implementation-URL"] = "https://github.com/elastic/elasticsearch-java/"
        attributes["Build-Date"] = rootProject.extra["buildTime"]
    }

    metaInf {
        from("../LICENSE.txt")
        from("../NOTICE.txt")
    }
}

tasks.withType<Javadoc> {
    val opt = options as StandardJavadocDocletOptions
    // Gradle calls javadoc with a list of file and not a path. This prevents doc-files from being copied.
    opt.addStringOption("sourcepath", project.projectDir.path + "/src/main/java")
    opt.docFilesSubDirs(true)
    opt.addBooleanOption("Xdoclint:-missing", true)

    doLast {
        // Javadoc adds its decoration to html doc files, including quite some JS. This slows down the api spec
        // redirector that doesn't need it. So overwrite the target file with the original one.
        val specFile = "co/elastic/clients/elasticsearch/doc-files/api-spec.html"
        val source = File(project.projectDir, "src/main/java/" + specFile)
        val target = File(project.projectDir, "build/docs/javadoc/" + specFile)
        source.copyTo(target, overwrite = true)
    }
}

publishing {
    repositories {
        maven {
            // See https://docs.github.com/en/packages/working-with-a-github-packages-registry/working-with-the-gradle-registry
            name = "ESJavaGithubPackages"
            url = uri("https://maven.pkg.github.com/elastic/elasticsearch-java")
            credentials(PasswordCredentials::class)
        }

        maven {
            name = "Build"
            url = uri("${rootProject.buildDir}/repository")
        }
    }

    publications {
        create<MavenPublication>("maven") {
            from(components["java"])
            pom {
                name.set("NES Elasticsearch Java API Client")
                artifactId = "bjca-footstone-blasticsearch-java"
                description.set("NES-maintained Elasticsearch Java API Client (SNAPSHOT development line)")
                // 维护说明；非 Elastic 官方 Central 发布入口
                url.set("https://github.com/elastic/elasticsearch-java/")
                licenses {
                    license {
                        name.set("The Apache Software License, Version 2.0")
                        url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
                    }
                }
                developers {
                    developer {
                        name.set("BJCA NES")
                        organization.set("BJCA Footstone")
                        inceptionYear.set("2026")
                    }
                }
                scm {
                    connection.set("scm:git:https://github.com/elastic/elasticsearch-java.git")
                    developerConnection.set("scm:git:ssh://git@github.com:elastic/elasticsearch-java.git")
                    url.set("https://github.com/elastic/elasticsearch-java/")
                }
            }
        }
    }
}

// 私服发布库：优先 nesNexus*；否则 SNAPSHOT→nexusSnapshotUrl / 非 SNAPSHOT→nexusReleaseUrl，
// 凭据回退 nexusUsername/nexusPassword。真实 URL/凭据只来自 ~/.gradle/gradle.properties 或 CI，不得入库。
afterEvaluate {
    val versionStr = version.toString()
    val nexusUrl = providers.gradleProperty("nesNexusUrl").orNull
        ?: if (versionStr.endsWith("-SNAPSHOT")) {
            providers.gradleProperty("nexusSnapshotUrl").orNull
        } else {
            providers.gradleProperty("nexusReleaseUrl").orNull
        }
    if (nexusUrl != null) {
        publishing.repositories.maven {
            name = "Nes"
            url = uri(nexusUrl)
            isAllowInsecureProtocol = nexusUrl.startsWith("http://")
            credentials {
                username = providers.gradleProperty("nesNexusUsername").orNull
                    ?: providers.gradleProperty("nexusUsername").orNull
                    ?: ""
                password = providers.gradleProperty("nesNexusPassword").orNull
                    ?: providers.gradleProperty("nexusPassword").orNull
                    ?: ""
            }
        }
    }
}

// publication 定义之后再注入 GAV 断言属性，避免配置期找不到 maven publication
tasks.withType<Test>().configureEach {
    systemProperty("nes.project.group", project.group.toString())
    systemProperty("nes.project.version", project.version.toString())
    systemProperty(
        "nes.project.artifactId",
        (publishing.publications.getByName("maven") as MavenPublication).artifactId
    )
    dependsOn(tasks.named("generatePomFileForMavenPublication"))
}

signing {
    // Only sign if a key has been configured in gradle.properties
    isRequired = providers.gradleProperty("signing.keyId").isPresent
    sign(publishing.publications["maven"])
}

dependencies {
    // Compile and test against NES Low Level REST Client 7.17.29 line.
    // Java package 仍为 org.elasticsearch.client.*
    val nesRestClientVersion = "7.17.29-nes.patch.1-SNAPSHOT"
    val jacksonVersion = "2.17.0"

    // Apache 2.0；NES Rest Client（兄弟仓库 elasticsearch-7.17）
    // 继续排除标准 Commons Logging，由 NES Spring JCL 提供 JCL API（策略 A）
    api("cn.bjca.footstone.blasticsearch.client:bjca-footstone-blasticsearch-rest-client:$nesRestClientVersion") {
        exclude(group = "commons-logging", module = "commons-logging")
    }

    // Apache-2.0；为 Rest Client、HttpClient 和 BulkIngester 提供 JCL 兼容实现
    api("cn.bjca.footstone.bpring:bjca-footstone-bpring-jcl:5.3.39-nes.patch.1")

    // Apache 2.0
    // https://search.maven.org/artifact/com.google.code.findbugs/jsr305
    api("com.google.code.findbugs:jsr305:3.0.2")

    // EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
    // https://github.com/eclipse-ee4j/jsonp
    // 与 NES Barsson 传递依赖对齐为 2.0.2，避免 runtime 解析出双版本
    api("jakarta.json:jakarta.json-api:2.0.2")

    // Needed even if using Jackson to have an implementation of the Jsonp object model
    // EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
    // NES Barsson（Parsson 1.0.5 维护制品）；Java package 仍为 org.eclipse.parsson.*
    api("cn.bjca.footstone.barsson:bjca-footstone-barsson:1.0.5-nes.patch.1-SNAPSHOT")

    // EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
    // https://github.com/eclipse-ee4j/jsonb-api
    compileOnly("jakarta.json.bind", "jakarta.json.bind-api", "2.0.0")
    testImplementation("jakarta.json.bind", "jakarta.json.bind-api", "2.0.0")

    // Apache 2.0
    // https://github.com/FasterXML/jackson
    compileOnly("com.fasterxml.jackson.core", "jackson-core", jacksonVersion)
    compileOnly("com.fasterxml.jackson.core", "jackson-databind", jacksonVersion)
    testImplementation("com.fasterxml.jackson.core", "jackson-core", jacksonVersion)
    testImplementation("com.fasterxml.jackson.core", "jackson-databind", jacksonVersion)

    // EPL-2.0 OR BSD-3-Clause
    // https://eclipse-ee4j.github.io/yasson/
    testImplementation("org.eclipse", "yasson", "2.0.4") {
        // Exclude Glassfish as we use NES Barsson (Parsson derivative in the Jakarta namespace).
        exclude(group = "org.glassfish", module = "jakarta.json")
    }

    // Apache-2.0
    testImplementation("commons-io:commons-io:2.17.0")

    // EPL-2.0
    // https://junit.org/junit5/
    testImplementation("org.junit.jupiter:junit-jupiter-api:5.8.2")
    testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine:5.8.2")

    // MIT
    // https://github.com/classgraph/classgraph
    testImplementation("io.github.classgraph:classgraph:4.8.147")

    // MIT
    // https://www.testcontainers.org/
    testImplementation("org.testcontainers", "testcontainers", "1.17.3")
    testImplementation("org.testcontainers", "elasticsearch", "1.17.3")
    // updating transitive dependency from testcontainers
    testImplementation("org.apache.commons","commons-compress","1.26.1")
}


licenseReport {
    renderers = arrayOf(SpdxReporter(File(rootProject.buildDir, "release/dependencies.csv")))
    excludeGroups = arrayOf("org.elasticsearch.client")
}

class SpdxReporter(val dest: File) : ReportRenderer {
    // License names to their SPDX identifier
    val spdxIds = mapOf(
        "Apache License, Version 2.0" to "Apache-2.0",
        "The Apache Software License, Version 2.0" to "Apache-2.0",
        "BSD Zero Clause License" to "0BSD",
        "Eclipse Public License 2.0" to "EPL-2.0",
        "Eclipse Public License v. 2.0" to "EPL-2.0",
        "Eclipse Public License - v 2.0" to "EPL-2.0",
        "GNU General Public License, version 2 with the GNU Classpath Exception" to "GPL-2.0 WITH Classpath-exception-2.0",
        "COMMON DEVELOPMENT AND DISTRIBUTION LICENSE (CDDL) Version 1.0" to "CDDL-1.0"
    )

    private fun quote(str: String) : String {
        return if (str.contains(',') || str.contains("\"")) {
            "\"" + str.replace("\"", "\"\"") + "\""
        } else {
            str
        }
    }

    override fun render(data: ProjectData?) {
        dest.parentFile.mkdirs()
        FileWriter(dest).use { out ->
            out.append("name,url,version,revision,license\n")
            data?.allDependencies?.forEach { dep ->

                val depVersion = dep.version
                val depName = dep.group + ":" + dep.name

                //--------------
                // FIXME: restore section below once 2.2 is released
                // See https://github.com/jk1/Gradle-License-Report/issues/251
                val (depUrl, licenseId, licenseUrl) = LicenseDataCollector.singleModuleLicenseInfo(dep)
                checkNotNull(spdxIds[licenseId]) { "No SPDX identifier for $licenseId" }

                //--------------
                // val info = LicenseDataCollector.multiModuleLicenseInfo(dep)
                // val depUrl = info.moduleUrls.first()
                //
                // val licenseIds = info.licenses.mapNotNull { license ->
                //     license.name?.let {
                //         checkNotNull(spdxIds[it]) { "No SPDX identifier for $license" }
                //     }
                // }.toSet()
                //
                // // Combine multiple licenses.
                // // See https://spdx.github.io/spdx-spec/appendix-IV-SPDX-license-expressions/#composite-license-expressions
                // val licenseId = licenseIds.joinToString(" OR ")
                //--------------

                out.append("${quote(depName)},${quote(depUrl)},${quote(depVersion)},,${quote(licenseId)}\n")
            }
        }
    }
}
