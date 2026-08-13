SHELL := /bin/bash
.DEFAULT_GOAL := help

# Makefile 只提供稳定入口；构建逻辑仍在 Gradle Wrapper / 脚本中。
GRADLEW := ./gradlew
SETUP_GRADLE := ./scripts/setup-gradle-local.sh
# 无 Docker 契约/门禁测试白名单（不得写成全量测试通过）
UNIT_TESTS := \
	co.elastic.clients.NesGavAlignmentTest \
	co.elastic.clients.elasticsearch._helpers.bulk.LoggingBridgeTest \
	co.elastic.clients.json.JsonpProviderBridgeTest \
	co.elastic.clients.transport.rest_client.RestClientAlignmentTest \
	co.elastic.clients.transport.VersionInfoTest

.PHONY: help setup-gradle clean check test-unit test build install publish-local deploy tree stop

help: ## 显示本地构建入口、前置条件与副作用
	@echo ""
	@echo "NES Elasticsearch Java API Client（SNAPSHOT 开发线）："
	@echo "  make help           - 显示本帮助；副作用：无"
	@echo "  make setup-gradle   - 预热精确 gradle-7.5.1-bin；副作用：写入本机 Gradle 缓存"
	@echo "  make clean          - 清理构建产物"
	@echo "  make check          - 编译 + checkstyle + forbiddenApis（无 Docker）"
	@echo "  make test-unit      - 无 Docker 契约/门禁测试白名单"
	@echo "  make test           - :java-client:test 全量（可能需要 Docker/Testcontainers）"
	@echo "  make build          - 本地门禁：setup + check + test-unit + 生成 POM"
	@echo "  make install        - publishToMavenLocal（NES SNAPSHOT）"
	@echo "  make publish-local  - 发布到 build/repository"
	@echo "  make deploy         - 发布到私服 Nexus（读 ~/.gradle/gradle.properties；副作用：远端写入）"
	@echo "  make tree           - 输出 java-client runtimeClasspath"
	@echo "  make stop           - 停止 Gradle daemon"
	@echo ""
	@echo "deploy 属性：nesNexusUrl 优先；否则 SNAPSHOT→nexusSnapshotUrl / 非 SNAPSHOT→nexusReleaseUrl；"
	@echo "凭据：nesNexusUsername/Password 或 nexusUsername/Password。仓库文件不保存真实值。"
	@echo "build/test-unit/install 均不隐式调用 deploy。非 SNAPSHOT RELEASE 仍须独立审批。"
	@echo "可覆盖：LOCAL_GRADLE_DIR（默认 \$$HOME/dev）、GRADLE_USER_HOME、UNPACK=0|1。"
	@echo ""

setup-gradle: ## 预热 Wrapper 精确要求的 Gradle 分发包
	@if [ -n "$(LOCAL_GRADLE_DIR)" ]; then \
		LOCAL_GRADLE_DIR="$(LOCAL_GRADLE_DIR)" "$(SETUP_GRADLE)"; \
	else \
		"$(SETUP_GRADLE)"; \
	fi

clean: setup-gradle ## 清理构建产物
	$(GRADLEW) clean

check: setup-gradle ## 静态检查与编译（无 Docker）
	$(GRADLEW) \
		:java-client:compileJava \
		:java-client:compileTestJava \
		:java-client:checkstyleMain \
		:java-client:checkstyleTest \
		:java-client:forbiddenApisMain

test-unit: setup-gradle ## 无 Docker 门禁测试（白名单）
	@args=""; \
	for t in $(UNIT_TESTS); do args="$$args --tests $$t"; done; \
	$(GRADLEW) :java-client:test $$args

test: setup-gradle ## 全量 java-client 测试（Docker 可能必需）
	@echo "注意：全量测试可能启动 Testcontainers / Elasticsearch 镜像。"
	$(GRADLEW) :java-client:test

build: setup-gradle check test-unit ## 本地门禁（不含 Docker 全量、不含远端 deploy）
	$(GRADLEW) :java-client:generatePomFileForMavenPublication
	@echo "build 完成：check + test-unit + POM 已生成（非全量集成测试）。"

install: setup-gradle ## 安装 NES SNAPSHOT 到 Maven Local
	$(GRADLEW) :java-client:publishToMavenLocal

publish-local: setup-gradle ## 发布到 build/repository
	$(GRADLEW) :java-client:publishAllPublicationsToBuildRepository

deploy: setup-gradle ## 发布到 Nexus 私服（唯一远端写入入口）
	@echo "将上传到 ~/.gradle 配置的 Nexus；不会打印凭据。"
	$(GRADLEW) nesJavaClientDeploy

tree: setup-gradle ## 输出 runtime 依赖树
	$(GRADLEW) :java-client:dependencies --configuration runtimeClasspath

stop: ## 停止 Gradle daemon
	$(GRADLEW) --stop
