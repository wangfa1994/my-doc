# Spec Delta: tech-stack

## Purpose

定义知识库项目的前后端与数据库版本基线、API 契约与认证机制，以及从单体演进到微服务的约束，为后续所有变更提供必须对齐的一致技术前提。

## ADDED Requirements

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
