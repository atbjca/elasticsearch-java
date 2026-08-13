## ADDED Requirements

### Requirement: 可选预热入口必须与 Makefile 对齐
当仓库提供 `setup-gradle` 时，该入口 SHALL 遵守 Wrapper 精确分发包规则，并 MUST 可通过环境变量选择本地 ZIP 搜索目录，不得把用户主目录绝对路径硬编码进仓库文件。

#### Scenario: 通过环境变量指定本地 ZIP 目录
- **WHEN** 调用者设置 `LOCAL_GRADLE_DIR` 指向含精确 `gradle-7.5.1-bin.zip` 的目录
- **THEN** 预热流程 MUST 使用该目录中的文件且仓库跟踪配置保持无个人路径
