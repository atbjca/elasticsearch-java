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
plugins {
    id("io.github.gradle-nexus.publish-plugin") version "2.0.0"
}

nexusPublishing {
    repositories {
        sonatype()
    }
}

repositories {
    mavenCentral()
}

group = "cn.bjca.footstone.blasticsearch.client"
description = "NES maintenance build of the Elasticsearch Java API Client"

val nexusPublicUrl = providers.gradleProperty("nexusPublicUrl").orNull
val nexusUsername = providers.gradleProperty("nexusUsername").orNull
val nexusPassword = providers.gradleProperty("nexusPassword").orNull

subprojects {
    group = rootProject.group
    version = rootProject.version
}

allprojects {
    group = "cn.bjca.footstone.blasticsearch.client"
    // Release manager provides a $VERSION. If not present, it's a local or CI snapshot build.
    // 默认：config/version.txt（现为 7.17.29-nes.patch.1）+ "-SNAPSHOT"
    version = System.getenv("VERSION") ?:
        (File(project.rootDir, "config/version.txt").readText().trim() + "-SNAPSHOT")

    repositories {
        // 私服参数由用户级 Gradle properties 或 CI secret 提供，仓库中不得保存实际值。
        if (nexusPublicUrl != null) {
            exclusiveContent {
                forRepository {
                    maven {
                        name = "BJCA-Nexus"
                        url = uri(nexusPublicUrl)
                        isAllowInsecureProtocol = nexusPublicUrl.startsWith("http://")
                        if (nexusUsername != null && nexusPassword != null) {
                            credentials {
                                username = nexusUsername
                                password = nexusPassword
                            }
                        }
                    }
                }
                filter {
                    includeGroup("cn.bjca.footstone.bpring")
                    // NES Parsson/Barsson JSON-P provider
                    includeGroup("cn.bjca.footstone.barsson")
                    // NES Elasticsearch Low Level REST Client
                    includeGroup("cn.bjca.footstone.blasticsearch.client")
                }
            }
        }
        maven {
            name = "Elastic-Snapshots"
            url = uri("https://snapshots.elastic.co/maven/")
        }
        mavenCentral()
    }

    apply(plugin = "checkstyle")
}

// Find git information.
// The ".git" directory may not exist when resolving dependencies in the Docker image build
if (File(rootProject.rootDir, ".git").isDirectory()) {
    val grgit = org.ajoberstar.grgit.Grgit.open(mapOf("currentDir" to rootProject.rootDir))
    rootProject.extra["gitHashFull"] = grgit.head().id
    rootProject.extra["gitCommitTime"] = grgit.head().dateTime.withZoneSameLocal(java.time.ZoneOffset.UTC)
    grgit.close()
}

rootProject.extra["buildTime"] = java.time.Instant.now().atZone(java.time.ZoneOffset.UTC)

tasks.register<Task>(name = "resolveDependencies") {
    group = "Build Setup"
    description = "Resolves and prefetches dependencies"
    doLast {
        rootProject.allprojects.forEach {
            it.buildscript.configurations.filter(Configuration::isCanBeResolved).forEach { it.resolve() }
            it.configurations.filter(Configuration::isCanBeResolved).forEach { it.resolve() }
        }
    }
}

tasks.register<Task>(name = "publishForReleaseManager") {
    group = "Publishing"
    description = "Publishes artifacts in a format suitable for the Elastic release manager"
    dependsOn(
        ":java-client:publishAllPublicationsToBuildRepository",
        ":java-client:generateLicenseReport"
    )
    doLast {
        val version = this.project.version.toString()
        val isSnapshot = version.endsWith("SNAPSHOT")

        println("Releasing version $version")

        val releaseDir = File(rootProject.buildDir, "release")
        releaseDir.mkdirs()

        File(rootProject.buildDir, "repository/co/elastic/clients").listFiles()?.forEach { artifact ->
            println("Releasing artifact " + artifact.name)

            val versionDir = File(artifact, version)
            var gotPom = false;

            versionDir.listFiles()?.forEach { file ->
                if (file.name.endsWith(".jar") || file.name.endsWith(".pom")) {
                    var name = file.name

                    if (isSnapshot) {
                        if (file.name.endsWith(".pom")) {
                            if (gotPom) throw GradleException("Multiple snapshots found in " + file.parentFile)
                            gotPom = true
                        }
                        name = name.replace(Regex("-\\d{8}\\.\\d{6}-\\d+"), "-SNAPSHOT")
                    }

                    file.copyTo(File(releaseDir, name), overwrite = true)
                }
            }
        }
    }
}

tasks.register("nesJavaClientDeploy") {
    group = "NES client publication"
    description = "将 java-client 发布到 ~/.gradle 配置的 Nexus（nesNexusUrl 或 nexusSnapshotUrl/nexusReleaseUrl）"
    // 延迟解析：Nes 仓库在 java-client afterEvaluate 中按属性注册
    dependsOn(provider {
        val publishTask = project(":java-client").tasks.findByName("publishMavenPublicationToNesRepository")
            ?: throw GradleException(
                "未配置 Nexus 发布 URL。请在 ~/.gradle/gradle.properties 设置 " +
                    "nesNexusUrl，或按版本设置 nexusSnapshotUrl / nexusReleaseUrl，以及 nexusUsername / nexusPassword。"
            )
        publishTask
    })
}
