# Spec Delta: tech-stack

## ADDED Requirements

### Requirement: 后端分层架构

后端每个业务模块 MUST 在模块内部按分层组织代码，包含 `controller`、`service`、`dto`、`dao`、`entity` 五层子包，分别承担请求处理、业务逻辑、数据传输、数据访问与数据模型职责。跨模块通用工具 MUST 集中在 `common/util`，不得散落在业务模块中。

#### Scenario: 模块内分层被检查
- **WHEN** 审查后端任一业务模块的包结构
- **THEN** 该模块下存在 controller、service、dto、dao、entity 五个子包，且各子包中的类职责与其层级一致

#### Scenario: 工具包归属被检查
- **WHEN** 审查后端通用工具的放置位置
- **THEN** 跨模块共用的工具类位于 common/util，业务模块内不含跨模块通用工具

#### Scenario: 模块边界保持
- **WHEN** 在引入分层结构后审查模块间依赖
- **THEN** 模块之间仍仅通过接口或契约交互，五层结构是模块内部组织方式，不产生跨模块的实体或仓储直接依赖

#### Scenario: 跨模块数据传输
- **WHEN** 模块 A 通过接口向模块 B 暴露数据
- **THEN** 接口传递的是模块 A 的 dto 包中定义的 DTO，而非模块 A 的 entity；common 中不存在共享 DTO 包

### Requirement: 配置类归属

所有 Spring 配置类 MUST 放在 `config` 包中，不得散落在业务包或其它层级。只被单一模块使用的配置 MUST 放在该模块的 `config` 子包；跨模块共享或影响整个应用的配置 MUST 放在与 `auth`/`ai` 同层的 `com.mydoc.config` 包。`common` MUST NOT 存放配置类。

#### Scenario: 模块配置归属被检查
- **WHEN** 审查某模块专属的配置类位置
- **THEN** 该配置类位于该模块的 config 子包中，不在 controller/service/dto/dao/entity 层

#### Scenario: 全局配置归属被检查
- **WHEN** 审查跨模块共享的配置类位置
- **THEN** 该配置类位于 com.mydoc.config 包中，且 common 下无配置类

### Requirement: 统一响应格式

所有业务 API MUST 以 `code` / `message` / `data` 三字段结构返回响应；`code` 为 0 表示成功、非 0 表示业务错误，`message` 为结果描述，`data` 为业务数据。系统 MUST 通过全局异常处理统一包装错误响应，不得由各 controller 各自拼接格式。框架管理的端点（actuator、OpenAPI/Swagger）不在此约束范围内。

#### Scenario: 成功响应结构
- **WHEN** 客户端成功调用任一业务 API
- **THEN** 响应体包含 code、message、data 三个字段，code 为 0，data 为该接口约定的业务数据

#### Scenario: 失败响应结构
- **WHEN** 业务 API 抛出异常或返回业务错误
- **THEN** 响应体仍为 code、message、data 三字段结构，code 为非 0 的错误码，message 描述错误，data 为 null 或空

#### Scenario: 格式一致性
- **WHEN** 审查多个不同模块的 controller 返回值
- **THEN** 所有业务响应均使用同一响应封装类型，不存在自行拼接的响应结构
