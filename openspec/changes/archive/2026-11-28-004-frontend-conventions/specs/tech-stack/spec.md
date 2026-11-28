# Spec Delta: tech-stack

## ADDED Requirements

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
