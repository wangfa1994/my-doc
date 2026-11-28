# tech-stack Specification

## Purpose

定义知识库项目的前后端与数据库版本基线、API 契约与认证机制，以及从单体演进到微服务的约束，为后续所有变更提供必须对齐的一致技术前提。

## Requirements

### Requirement: 后端技术基线

后端系统 MUST 基于 Java 21、Maven 与 Spring Boot 3.5.16 构建，第一版 MUST 以单体应用形态交付。

#### Scenario: 后端技术栈被检查
- **WHEN** 审查后端项目的构建配置与依赖声明
- **THEN** Java 版本为 21、构建工具为 Maven、Spring Boot 版本为 3.5.16，且应用以单一可运行服务部署

### Requirement: 前端技术基线

前端系统 MUST 基于 Vue 3.5、TypeScript、Arco Design Vue、Pinia、Vue Router、TailwindCSS 与 Tiptap 构建，并作为独立应用与后端分离部署。

#### Scenario: 前端技术栈被检查
- **WHEN** 审查前端项目的依赖声明
- **THEN** 上述框架与库均以约定版本存在，且前端工程可独立构建为静态资源而不依赖后端运行时

### Requirement: 数据库基线

系统 MUST 使用 PostgreSQL 18.7 作为关系型数据存储。

#### Scenario: 数据库版本被检查
- **WHEN** 连接项目运行环境的数据存储
- **THEN** 服务为 PostgreSQL 且版本为 18.7

### Requirement: API 契约文档

后端服务 MUST 在运行时提供符合 OpenAPI 3.1 的机器可读契约文档，供前端生成类型定义与发起请求。

#### Scenario: 获取 API 契约
- **WHEN** 请求后端的 OpenAPI 文档端点
- **THEN** 返回可被解析的 OpenAPI 3.1 文档，包含可用的 API 路径、请求与响应结构

### Requirement: API 契约的单一来源

API 结构 MUST 以后端生成的 OpenAPI 文档为单一事实来源，前端的 API 类型定义 MUST 由该文档生成，不得手工维护重复副本。

#### Scenario: 前端类型与契约同步
- **WHEN** 后端 API 结构发生变化并重新生成 OpenAPI 文档
- **THEN** 前端可依据同一份文档重新生成类型定义，且不存在需要同步修改的手写类型副本

### Requirement: 认证机制

系统 MUST 使用 Spring Security 与 JWT 实现无状态认证，登录成功后签发的 JWT MUST 由服务端验签后才允许访问受保护资源。

#### Scenario: 受保护资源访问
- **WHEN** 客户端在未携带有效 JWT 的情况下请求受保护 API
- **THEN** 服务端拒绝该请求并返回认证失败响应

#### Scenario: 有效令牌访问
- **WHEN** 客户端携带服务端签发且未过期的 JWT 请求受保护 API
- **THEN** 服务端验签通过并正常处理该请求

### Requirement: 认证服务的演进边界

认证逻辑 MUST 在第一版中以单体内部独立模块存在，并 MUST 保持可提取为独立 `doc-auth` 服务的边界；微服务阶段的 `doc-gateway` MUST 只负责路由、JWT 验签与限流，MUST NOT 承担登录或用户管理职责。

#### Scenario: 认证模块边界被检查
- **WHEN** 审查单体后端的认证相关代码组织
- **THEN** 认证逻辑集中在独立模块中，并通过接口向其他模块提供认证能力，其他模块不直接依赖其实现细节

### Requirement: 服务拆分演进路径

后端架构 MUST 以单体为第一版交付形态，并 MUST 按 `doc-gateway`、`doc-auth`、`doc-business`、`doc-ai` 的服务边界组织模块，以支持后续拆分为微服务。

#### Scenario: 模块边界与未来服务对应
- **WHEN** 审查后端模块划分
- **THEN** 存在与上述服务边界对应的模块，且模块之间仅通过接口或契约交互

### Requirement: 富文本内容格式

Tiptap 编辑器产生的内容 MUST 以 JSON 格式持久化，MUST NOT 以 HTML 字符串作为存储格式。

#### Scenario: 富文本内容被保存
- **WHEN** 用户通过 Tiptap 编辑并保存知识库文档内容
- **THEN** 后端持久化的是可解析的 JSON 文档结构而非 HTML 字符串

### Requirement: 前后端部署分离

前端静态资源与后端服务 MUST 独立构建与部署，前端 MUST 可通过 API 地址配置连接不同环境的后端。

#### Scenario: 环境切换
- **WHEN** 前端部署到不同环境
- **THEN** 仅需修改 API 地址配置即可连接到对应环境的后端，无需重新构建后端或改动前端业务逻辑

### Requirement: 样式职责分工

前端样式 MUST 遵循 Arco Design Vue 负责组件、TailwindCSS 负责布局与间距的分工，TailwindCSS MUST NOT 用于覆盖 Arco 组件内部样式。

#### Scenario: 样式职责被检查
- **WHEN** 审查前端样式代码
- **THEN** 组件外观由 Arco 提供，TailwindCSS 仅用于布局容器与间距工具类，不存在针对 Arco 组件内部结构的样式覆盖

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

### Requirement: 前端目录与职责边界

前端 MUST 以功能优先方式组织代码，每个业务功能位于 `src/features/<feature>/`，并在功能内部按职责放置 `views`、`components`、`stores`、`api`、`composables`、`types`。跨功能复用的组件、状态、工具与类型 MUST 放在 `src/shared/`，`features/A/**` MUST NOT 直接 import `features/B/**`，`shared/**` MUST NOT import `features/**`。`src/router/` 只声明路由，MUST NOT 承载页面逻辑。

#### Scenario: 功能目录被检查
- **WHEN** 审查前端某一业务功能的代码组织
- **THEN** 该功能位于 `src/features/<feature>/` 下，且其页面、组件、状态、请求、组合式逻辑与类型分别放在职责匹配的目录中

#### Scenario: 跨功能依赖被检查
- **WHEN** 审查 `features/A/**` 的 import
- **THEN** 不存在对 `features/B/**` 的直接依赖；需要复用时能力已提升到 `shared/` 并通过 `shared/` 引用

#### Scenario: shared 依赖方向被检查
- **WHEN** 审查 `shared/**` 的 import
- **THEN** 不存在对任何 `features/**` 的依赖，`shared/` 保持业务中立

#### Scenario: 路由职责被检查
- **WHEN** 审查 `src/router/` 中的代码
- **THEN** 其中只有路由声明与页面 import，不包含业务判断或内联页面组件

### Requirement: 前端 API 边界

前端业务请求 MUST 通过 `src/shared/api/client.ts` 发出，页面与组件 MUST NOT 直接调用 `fetch`。客户端 MUST 按后端 `Result(code, message, data)` 解析响应：`code` 为 0 时返回 `data`，非 0 时抛出携带 `code` 与 `message` 的 `ApiError`；HTTP 非 2xx MUST 抛出 `ApiError`。API 类型 MUST 从后端 OpenAPI 生成并放在 `src/shared/api/generated/`，业务代码 MUST NOT 手写业务响应类型。

#### Scenario: 成功响应被解包
- **WHEN** 客户端收到 `code=0` 且含业务 `data` 的响应
- **THEN** `apiClient` 返回 `data`，调用方无需接触 `code` 与 `message`

#### Scenario: 业务错误被抛出
- **WHEN** 客户端收到 `code` 非 0 的响应
- **THEN** `apiClient` 抛出 `ApiError`，其 `code` 与 `message` 分别等于响应中的值与描述

#### Scenario: HTTP 错误被抛出
- **WHEN** 请求返回非 2xx HTTP 状态码
- **THEN** `apiClient` 抛出 `ApiError`，其 `code` 等于该 HTTP 状态码

#### Scenario: API 类型来源被检查
- **WHEN** 审查页面或功能 API 的类型声明
- **THEN** 业务响应类型从 `src/shared/api/generated/` 的生成类型派生，不存在手写重复副本

### Requirement: 前端样式与组件边界

前端 MUST 使用 Arco Design Vue 提供组件外观，TailwindCSS MUST 仅用于布局、间距与响应式排版。TailwindCSS MUST NOT 用于覆盖 Arco 组件内部样式；需要调整组件外观时 MUST 通过 Arco 的 props、slots 或主题配置实现。

#### Scenario: 样式职责被检查
- **WHEN** 审查前端样式代码
- **THEN** 组件外观由 Arco 提供，TailwindCSS 仅出现在布局容器、间距与响应式工具类中

#### Scenario: 组件外观调整被检查
- **WHEN** 需要改变 Arco 组件外观
- **THEN** 变更通过 props、slots 或主题配置完成，不存在针对 Arco 组件内部结构的 Tailwind 覆盖
