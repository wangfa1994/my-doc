# Frontend Conventions Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 为前端建立功能优先的代码组织与 API 边界规约，并把现有脚手架迁移到与规约一致的状态。

**Architecture:** 前端按 `src/features/<feature>/` 组织业务功能，跨功能复用能力提升到 `src/shared/`；`shared/api/client.ts` 是唯一 fetch 入口并统一解包后端 `Result`；规约以 `docs/governance/frontend-conventions.md` 为单一事实来源，通过 `004-frontend-conventions` 变更落地并归档。

**Tech Stack:** Vue 3.5 + TypeScript 5.9 + Vite 8 + Pinia 4 + Vue Router 5 + Arco Design Vue + TailwindCSS 4 + Vitest + openapi-typescript + OpenSpec 2.1.1

**Spec:** `docs/superpowers/specs/2026-11-28-frontend-conventions-design.md`

## Global Constraints

- 所有工件用中文；OpenSpec 结构标题与 SHALL/MUST 保留英文。
- 变更名固定为 `004-frontend-conventions`，遵循 `NNN-功能名`。
- 遵循项目约定：**整个 OpenSpec 变更只创建一个提交**；任务内不单独提交。
- 实现阶段强制 TDD：先写失败测试、再看失败、再最小实现、再验证通过。生成代码、配置与文档除外。
- 前端技术栈不得变更；不引入新 UI 库、状态库或路由方案。
- Arco 负责组件外观，Tailwind 只负责布局与间距；禁止 Tailwind 覆盖 Arco 组件内部样式。
- 前端只允许 `src/shared/api/client.ts` 直接调用 `fetch`。
- 业务 API 必须按后端 `Result(code, message, data)` 解析；`code=0` 才返回 `data`。
- API 类型必须从 OpenAPI 生成并放在 `src/shared/api/generated/`，禁止手写业务响应类型。
- `features/A/**` 禁止直接 import `features/B/**`；`shared/**` 禁止 import `features/**`。
- 本次不引入 ESLint import-boundary 规则、不改 CI；只用文档、review checklist 与本地命令验收。

## Review Focus

- 后端返回 `code=0` 时，客户端必须把 `data` 交给调用方，而不是把整个 `Result` 泄漏给页面。
- 后端返回 `code!=0` 时，客户端必须抛出携带 `code` 与 `message` 的 `ApiError`，页面不能显示半成品数据。
- HTTP 非 2xx 时，客户端必须抛出 `ApiError`，不能静默返回空数据。
- 跨功能直接 import（`features/A` 引 `features/B`）必须被 review checklist 捕获；对应检查命令见 Task 2。
- Tailwind 覆盖 Arco 内部样式必须被 review checklist 捕获；对应检查项见 Task 2。

---

## File Structure

**Create:**
- `openspec/changes/004-frontend-conventions/.openspec.yaml`
- `openspec/changes/004-frontend-conventions/README.md`
- `openspec/changes/004-frontend-conventions/proposal.md`
- `openspec/changes/004-frontend-conventions/design.md`
- `openspec/changes/004-frontend-conventions/specs/tech-stack/spec.md`
- `openspec/changes/004-frontend-conventions/tasks.md`
- `docs/governance/frontend-conventions.md`
- `my-doc-frontend/vitest.config.ts`
- `my-doc-frontend/src/shared/api/client.ts`
- `my-doc-frontend/src/shared/api/client.test.ts`
- `my-doc-frontend/src/shared/api/generated/schema.d.ts`
- `my-doc-frontend/src/shared/stores/app.ts`
- `my-doc-frontend/src/features/home/api/homeApi.ts`
- `my-doc-frontend/src/features/home/views/HomeView.vue`
- `my-doc-frontend/src/features/home/views/HomeView.test.ts`

**Modify:**
- `package.json`：新增 `test`、`generate:api` 脚本与 devDependencies。
- `src/router/index.ts`：改为 import `src/features/home/views/HomeView.vue`。
- `AGENTS.md`：新增前端规约强制引用。
- `openspec/config.yaml`：context 新增前端规约引用。
- `docs/governance/constitution.md`：新增只引用前端规约的原则条款。
- `openspec/specs/tech-stack/spec.md`：归档时合入前端规约增量。

**Delete:**
- `my-doc-frontend/src/api/index.ts`
- `my-doc-frontend/src/stores/index.ts`
- `my-doc-frontend/src/views/HomeView.vue`

---

### Task 1: 创建 OpenSpec 变更工件

**Files:**
- Create: `openspec/changes/004-frontend-conventions/.openspec.yaml`
- Create: `openspec/changes/004-frontend-conventions/README.md`
- Create: `openspec/changes/004-frontend-conventions/proposal.md`
- Create: `openspec/changes/004-frontend-conventions/design.md`
- Create: `openspec/changes/004-frontend-conventions/specs/tech-stack/spec.md`
- Create: `openspec/changes/004-frontend-conventions/tasks.md`

**Interfaces:**
- Consumes: `docs/superpowers/specs/2026-11-28-frontend-conventions-design.md`
- Produces: 已验证的 OpenSpec 变更 `004-frontend-conventions`，后续任务按 `tasks.md` 执行。

- [ ] **Step 1: 生成变更骨架**

Run: `openspec new change 004-frontend-conventions`

Expected: 创建 `openspec/changes/004-frontend-conventions/`，schema 为 `spec-driven`。

- [ ] **Step 2: 写 proposal**

`proposal.md` 必须写明：Why 是防止前端乱写乱放并与后端模块优先治理对齐；What Changes 包括功能优先目录、`shared` 边界、Result 解包、OpenAPI 生成类型、治理引用、脚手架迁移；Capabilities 只修改 `tech-stack`。

- [ ] **Step 3: 写 delta spec**

`specs/tech-stack/spec.md` 使用 `## ADDED Requirements`，至少新增三条 Requirement：
  1. `前端目录与职责边界`：功能优先、`shared` 唯一跨功能落点、禁止跨功能直接依赖。每条 Requirement MUST 带可检查 Scenario。
  2. `前端 API 边界`：唯一 fetch 入口、Result 解包、ApiError、OpenAPI 生成类型。
  3. `前端样式与组件边界`：Arco 外观、Tailwind 布局、禁止覆盖内部样式。

- [ ] **Step 4: 写 design 与 tasks**

`design.md` 从已批准设计稿提炼决策与理由，不复制完整文件清单；`tasks.md` 按本计划的 Task 2–7 写成可打勾任务，不写实现代码。

- [ ] **Step 5: 验证变更工件**

Run: `openspec validate 004-frontend-conventions --strict && openspec status --change 004-frontend-conventions --json`

Expected: `Change '004-frontend-conventions' is valid`；4/4 artifacts complete；`state: ready`。

---

### Task 2: 固化前端规约与治理引用

**Files:**
- Create: `docs/governance/frontend-conventions.md`
- Modify: `AGENTS.md`
- Modify: `openspec/config.yaml`
- Modify: `docs/governance/constitution.md`

**Interfaces:**
- Consumes: Task 1 的 delta spec 与已批准设计稿。
- Produces: 前端规约单一事实来源；治理入口只引用该文档。

- [ ] **Step 1: 写前端规约文档**

`docs/governance/frontend-conventions.md` 必须包含：适用范围、功能优先目录树、views/components/stores/api/composables/types 职责、依赖方向、`shared` 提升规则、Result 解包规则、OpenAPI 生成类型规则、Arco/Tailwind 边界、编码检查清单。检查清单 MUST 包含“跨功能 import”与“Tailwind 覆盖 Arco 内部样式”两项。

- [ ] **Step 2: 增加治理引用**

在 `AGENTS.md` “项目约定”增加：所有前端代码必须遵循 `docs/governance/frontend-conventions.md`。在 `openspec/config.yaml` context 增加同一引用。在 `docs/governance/constitution.md` 增加原则条款，只引用文档、不复制细节。

- [ ] **Step 3: 验证引用与 context**

Run:

```bash
grep -n 'frontend-conventions.md' AGENTS.md openspec/config.yaml docs/governance/constitution.md
openspec instructions apply --change 004-frontend-conventions --json | python3 -c 'import json,sys; print(json.load(sys.stdin)["context"])'
```

Expected: 三处引用均存在；context 输出包含前端规约引用。

---

### Task 3: 测试工具链与统一 API 客户端

**Files:**
- Modify: `package.json`
- Create: `my-doc-frontend/vitest.config.ts`
- Create: `my-doc-frontend/src/shared/api/client.test.ts`
- Create: `my-doc-frontend/src/shared/api/client.ts`

**Interfaces:**
- Consumes: 后端 `Result(code, message, data)` 契约。
- Produces:
  - `export class ApiError extends Error { code: number; constructor(code: number, message: string) }`
  - `export async function apiClient<T>(path: string, init?: RequestInit): Promise<T>`
  - `BASE_URL = import.meta.env.VITE_API_BASE_URL || '/api'`

- [ ] **Step 1: 安装测试依赖并配置脚本**

Run: `npm install -D vitest @vue/test-utils jsdom`

在 `package.json` scripts 增加 `"test": "vitest run"`。创建 `vitest.config.ts`，使用 `environment: 'jsdom'`，并复用 `@/` 别名。

- [ ] **Step 2: 写失败测试**

在 `src/shared/api/client.test.ts` 写三个测试：
  1. `returns data when backend code is 0`：mock `fetch` 返回 `{code:0,message:'success',data:{service:'my-doc-backend',status:'UP'}}`，断言 `apiClient('/')` resolves 为 `{service:'my-doc-backend',status:'UP'}`。
  2. `throws ApiError carrying code and message when code is non-zero`：mock 返回 `{code:1001,message:'business failed',data:null}`，断言 rejects `ApiError`，`code === 1001`、`message === 'business failed'`。
  3. `throws ApiError with HTTP status when response is not ok`：mock 返回 status 401，断言 rejects `ApiError`，`code === 401`。

- [ ] **Step 3: 验证 RED**

Run: `npm run test -- src/shared/api/client.test.ts`

Expected: FAIL，原因是 `client.ts` 不存在或导出缺失。

- [ ] **Step 4: 实现最小客户端**

在 `src/shared/api/client.ts` 实现 `ApiError` 与 `apiClient<T>`：
  - 用 `fetch(`${BASE_URL}${path}`, init)` 请求；
  - `response.ok === false` 时抛 `new ApiError(response.status, \`HTTP ${response.status}\`)`
  - 解析 JSON 为 `Result<T>`；`code === 0` 返回 `data`；否则抛 `new ApiError(code, message)`。

- [ ] **Step 5: 验证 GREEN**

Run: `npm run test -- src/shared/api/client.test.ts`

Expected: 3 passed, 0 failed。

---

### Task 4: 生成 OpenAPI 类型

**Files:**
- Modify: `package.json`
- Create: `my-doc-frontend/src/shared/api/generated/schema.d.ts`

**Interfaces:**
- Consumes: 后端运行中的 `/v3/api-docs`。
- Produces: `src/shared/api/generated/schema.d.ts` 中的 `paths` 类型，供 `homeApi.ts` 派生 `HomeStatus`。

- [ ] **Step 1: 安装生成工具并配置脚本**

Run: `npm install -D openapi-typescript`

在 `package.json` scripts 增加：

```json
"generate:api": "openapi-typescript http://localhost:8080/v3/api-docs -o src/shared/api/generated/schema.d.ts"
```

- [ ] **Step 2: 启动后端并生成类型**

Run:

```bash
DB_PASSWORD=root123 mvn -f my-doc-backend/pom.xml spring-boot:run
curl -sS --retry 30 --retry-delay 1 --retry-connrefused http://localhost:8080/actuator/health
npm run generate:api
```

Expected: health 返回 `{"status":"UP"}`；生成文件存在且包含 `"/":` 路径条目。

- [ ] **Step 3: 停止后端并验证类型可用**

Stop the backend process. Run: `npm run typecheck`

Expected: exit 0，生成类型不产生类型错误。

---

### Task 5: 迁移脚手架到功能优先结构

**Files:**
- Create: `my-doc-frontend/src/shared/stores/app.ts`
- Create: `my-doc-frontend/src/features/home/api/homeApi.ts`
- Create: `my-doc-frontend/src/features/home/views/HomeView.vue`
- Create: `my-doc-frontend/src/features/home/views/HomeView.test.ts`
- Modify: `my-doc-frontend/src/router/index.ts`
- Delete: `my-doc-frontend/src/api/index.ts`
- Delete: `my-doc-frontend/src/stores/index.ts`
- Delete: `my-doc-frontend/src/views/HomeView.vue`

**Interfaces:**
- Consumes: `apiClient<T>` from Task 3；`paths` from Task 4。
- Produces:
  - `export const useAppStore` from `@/shared/stores/app`
  - `export type HomeStatus`
  - `export function getHomeStatus(): Promise<HomeStatus>`
  - default export `HomeView.vue` from `@/features/home/views/HomeView.vue`

- [ ] **Step 1: 写失败组件测试**

在 `src/features/home/views/HomeView.test.ts` 写测试：
  - mock `@/features/home/api/homeApi` 的 `getHomeStatus` 返回 `{service:'my-doc-backend',status:'UP'}`；
  - `setActivePinia(createPinia())`；
  - mount `HomeView.vue`，stub `ArcoButton`；
  - 断言渲染文本包含 `my-doc 知识库` 与 `my-doc-backend UP`。

- [ ] **Step 2: 验证 RED**

Run: `npm run test -- src/features/home/views/HomeView.test.ts`

Expected: FAIL，原因是 `HomeView.vue` 新路径不存在。

- [ ] **Step 3: 创建共享 store 与功能 API**

创建 `src/shared/stores/app.ts`，从旧 `src/stores/index.ts` 迁移 `useAppStore`，保持 `title: 'my-doc 知识库'`。

创建 `src/features/home/api/homeApi.ts`：
  - `export type HomeStatus` 从 `paths['/']['get']` 的 200 响应 `data` 派生；若生成文件的路径表达式不同，以生成文件中的实际表达式为准，但 MUST 从生成类型派生，禁止手写响应字段；
  - `export function getHomeStatus(): Promise<HomeStatus>` 调用 `apiClient<HomeStatus>('/')`。

- [ ] **Step 4: 迁移 HomeView 与路由**

把 `src/views/HomeView.vue` 移到 `src/features/home/views/HomeView.vue`，修改 import：
  - `useAppStore` 改为 `@/shared/stores/app`
  - `apiGet` 改为 `getHomeStatus`
  - `onMounted` 中调用 `const data = await getHomeStatus()`，保持 `backendStatus.value = \`${data.service} ${data.status}\``

修改 `src/router/index.ts` import `@/features/home/views/HomeView.vue`。删除三个旧文件。

- [ ] **Step 5: 验证 GREEN 与全量测试**

Run:

```bash
npm run test -- src/features/home/views/HomeView.test.ts
npm run test
npm run typecheck
npm run build
```

Expected: 组件测试通过；全量测试通过；typecheck exit 0；build exit 0。

---

### Task 6: 全量验证与人工确认

**Files:** 无新增文件。

**Interfaces:**
- Consumes: Task 1–5 的全部产物。
- Produces: 可归档的验证证据。

- [ ] **Step 1: 运行前端验证命令**

Run: `npm run test && npm run typecheck && npm run build`

Expected: 全部 exit 0；测试数量不少于 4（3 个 client 测试 + 1 个 HomeView 测试）。

- [ ] **Step 2: 运行 OpenSpec 验证**

Run: `openspec validate --all && openspec instructions apply --change 004-frontend-conventions --json | python3 -c 'import json,sys; d=json.load(sys.stdin); print(d["state"], d["progress"])'`

Expected: `openspec validate --all` 全部通过；`state: all_done`，`progress.complete == progress.total`。

- [ ] **Step 3: 人工确认运行时行为**

启动前端 dev server 与后端（沿用 `DB_PASSWORD=root123`），打开首页，确认页面中“后端状态”显示 `my-doc-backend UP`，且浏览器控制台无 `fetch` 或类型错误。停止两个进程。

---

### Task 7: 归档变更并提交

**Files:**
- Archive: `openspec/changes/004-frontend-conventions/` → `openspec/changes/archive/2026-11-28-004-frontend-conventions/`
- Modify: `openspec/specs/tech-stack/spec.md`

**Interfaces:**
- Consumes: Task 6 的验证证据。
- Produces: 已归档变更、已同步主规范、单一 Git 提交。

- [ ] **Step 1: 同步 delta spec 到主规范**

按 `openspec-sync-specs` 工作流，把 `004-frontend-conventions` 的三条 ADDED Requirements 合入 `openspec/specs/tech-stack/spec.md`，保留已有 Purpose 与 Requirement 顺序，不留下 delta 操作标题。

Run: `openspec validate --specs`

Expected: `spec/tech-stack` passed。

- [ ] **Step 2: 归档变更**

Run: `mv openspec/changes/004-frontend-conventions openspec/changes/archive/2026-11-28-004-frontend-conventions`

Expected: `.openspec.yaml` 随目录一起进入归档；`openspec list --json` 无 active changes。

- [ ] **Step 3: 最终验证**

Run: `openspec validate --all && git status --short`

Expected: validate 全部通过；工作树仅剩本次变更相关文件。

- [ ] **Step 4: 创建唯一提交**

Run: `git add -A && git commit -m "004-frontend-conventions: 前端编码规约与脚手架迁移"`

Expected: 一个提交包含设计稿、OpenSpec 工件、规约文档、测试工具链、前端迁移、归档与主规范同步。

---

## Self-Review Notes

- 设计稿中的每个决策均映射到 Task 1–7：目录结构/依赖方向 → Task 2，Result 解包 → Task 3，OpenAPI 生成 → Task 4，迁移 → Task 5，治理引用 → Task 2，归档 → Task 7。
- Review Focus 五项分别由 Task 3 测试、Task 2 checklist/验证命令覆盖。
- `apiClient`、`ApiError`、`getHomeStatus`、`HomeStatus` 名称在 Task 3–5 中保持一致。
- 提交策略与项目约定一致：整个 OpenSpec 变更一个提交，见 Task 7。
