# Design

## Context

后端 `003-restructure-mvc` 已建立模块优先与统一响应规范。前端技术栈已锁定为 Vue 3.5 + TypeScript + Arco Design Vue + Pinia + Vue Router + TailwindCSS + Tiptap，但当前脚手架只有平铺目录；`HomeView.vue` 仍按旧裸响应解析 `/`，且手写内联响应类型，与技术基线冲突。

## Goals / Non-Goals

**Goals:**
- 防止前端页面、组件、状态、请求、类型随意堆放。
- 建立功能优先目录与 `shared` 唯一跨功能落点。
- 统一 Result 解包与 OpenAPI 生成类型来源。
- 把规约写入治理层，使后续前端变更自动对齐。
- 迁移现有脚手架，消除已知不一致。

**Non-Goals:**
- 不改变已锁定技术栈，不引入新 UI/状态/路由方案。
- 不实现具体业务页面或登录、编辑器等功能。
- 不修改后端代码或 API 契约。
- 不新增 ESLint import-boundary 规则或 CI 工作流。

## Decisions

### 决策一：功能优先，而非层级优先

采用 `src/features/<feature>/` 作为业务功能根目录，内部按职责放 `views/components/stores/api/composables/types`；只创建实际用到的目录。跨功能复用能力提升到 `src/shared/`，禁止跨功能直接 import。该结构与后端模块优先一致，删除或拆分功能时影响范围清晰。

### 决策二：前端 MVC 映射

Vue 3 不照搬后端 MVC：`views/components` 是 View，`stores/types` 是状态与数据模型，`composables` 是交互编排，`api` 是请求边界。Router 只声明路由，`main.ts` 只装配应用。

### 决策三：统一 API 边界

`src/shared/api/client.ts` 是唯一 fetch 入口。`code=0` 返回 `data`，非 0 或 HTTP 错误抛出 `ApiError`。业务功能通过自身 `api/` 调用客户端，页面不直接处理 `code/message/data`。

### 决策四：API 类型由 OpenAPI 生成

新增 `openapi-typescript` 与 `generate:api` 脚本，生成物放 `src/shared/api/generated/` 并入库。实现阶段可启动本地后端生成类型，后续开发无需每次启动后端。业务代码从生成类型派生，不手写响应类型。

### 决策五：样式与组件边界

Arco 负责组件外观，Tailwind 只负责布局与间距。禁止用 Tailwind 覆盖 Arco 组件内部结构；需要改变外观时通过 props、slots 或主题配置。

### 决策六：规约单一来源与治理接入

`docs/governance/frontend-conventions.md` 是前端规约唯一事实来源；`AGENTS.md`、`openspec/config.yaml`、宪法只引用，不复制细节。本次变更通过 `004-frontend-conventions` 管理，归档后合入 `openspec/specs/tech-stack/spec.md`。

## Risks / Trade-offs

- 功能边界判断主观 → 规则明确“只有真正跨功能复用才提升”，review 检查依赖方向。
- 生成类型依赖后端可用 → 生成物入库，日常开发不需要后端。
- 迁移触碰现有首页 → 先写失败测试，再迁移，最后跑 test/typecheck/build。
- 新增测试工具链 → 只引入 Vitest 最小组合，不引入 E2E。

## Migration Plan

1. 创建 OpenSpec 变更工件。
2. 写前端规约文档与治理引用。
3. 引入 Vitest，先写失败测试，再实现统一 API 客户端。
4. 从本地后端生成 OpenAPI 类型。
5. 迁移 `HomeView`、store、API 客户端与路由，修正 Result 解析。
6. 运行全量验证并人工确认首页。
7. 同步主规范、归档变更并提交一个 `004-frontend-conventions` 提交。

## Open Questions

无。范围与组织方式已由人类伙伴确认。
