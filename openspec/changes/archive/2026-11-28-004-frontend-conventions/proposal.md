# Proposal

## Why

后端已通过 `003-restructure-mvc` 固化了模块优先结构与统一响应规范。前端目前只有平铺的 `api/`、`router/`、`stores/`、`views/`、`styles/`，缺少明确的功能边界与依赖方向，后续业务开发容易出现页面、组件、状态、请求和类型随意堆放。同时 `HomeView.vue` 仍按后端旧的裸响应结构解析 `/`，与技术基线中“API 类型由 OpenAPI 生成”的要求不一致。

## What Changes

- 前端采用**功能优先**目录：`src/features/<feature>/` 内放置该功能的 `views`、`components`、`stores`、`api`、`composables`、`types`；只创建实际用到的子目录。
- 跨功能复用能力必须提升到 `src/shared/`，禁止 `features/A` 直接 import `features/B`，`shared` 禁止反向依赖 `features`。
- 明确前端“MVC”映射：`views/components` 为 View，`stores/types` 为状态与数据模型，`composables` 为交互编排，`api` 为请求边界；Router 只声明路由。
- 新增 `src/shared/api/client.ts` 作为唯一 fetch 入口，统一解包后端 `Result(code, message, data)`：`code=0` 返回 `data`，非 0 或 HTTP 错误抛出 `ApiError`。
- API 类型从后端 OpenAPI 生成并放在 `src/shared/api/generated/`，禁止页面手写业务响应类型。
- 新建 `docs/governance/frontend-conventions.md` 作为前端规约唯一事实来源，并在 `AGENTS.md`、`openspec/config.yaml`、`docs/governance/constitution.md` 中增加引用。
- 迁移现有脚手架：移动 `HomeView`、store 与 API 客户端，修正 `/` 的 Result 解析，并引入 Vitest 覆盖响应解包与首页渲染。

## Capabilities

### New Capabilities

无。

### Modified Capabilities

- `tech-stack`: 新增“前端目录与职责边界”“前端 API 边界”“前端样式与组件边界”三条行为需求。

## Impact

- 调整 `my-doc-frontend/src/` 下现有文件位置与 import 路径。
- 新增测试工具链与 OpenAPI 类型生成脚本，修改 `package.json`。
- 新增 `docs/governance/frontend-conventions.md`；更新治理入口与 OpenSpec context。
- 不影响后端代码、数据库、API 契约或已归档的服务边界规范。
