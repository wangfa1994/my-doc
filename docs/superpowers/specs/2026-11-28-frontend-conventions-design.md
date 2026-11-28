# 前端编码规约与脚手架迁移设计（草案）

> 状态：等待人类伙伴确认本设计。确认前不写业务代码、不创建 OpenSpec 变更工件。
> 日期：2026-11-28

## 背景与意图

后端已经通过 `003-restructure-mvc` 固化了模块优先、配置归属、DTO 归属与统一响应规范，并写入 `docs/governance/backend-conventions.md`。前端目前只有最小脚手架：`src/` 下平铺 `api/`、`router/`、`stores/`、`views/`、`styles/`，没有 `components/`、`composables/` 或类型目录；同时 `HomeView.vue` 仍按后端旧的裸响应结构解析 `/`，而后端现在统一返回 `Result(code, message, data)`。

需要制定前端代码组织与编码规约，防止后续业务开发把页面、组件、状态、请求和类型随意堆放；并把当前脚手架迁到与新规约一致的状态，避免规范一落地就被现有代码违反。

## 目标

- 给前端建立一套可审查、可执行的目录与职责边界，重点约束“文件放哪里、谁能依赖谁、数据怎么流”。
- 采用功能优先组织，与后端模块优先思路对齐，但按 Vue 3 的习惯定义职责，不机械照搬 MVC。
- 统一 API 边界：前端只从单一客户端层读取后端 `Result`，`code=0` 才把 `data` 交给业务；API 类型从 OpenAPI 生成，不在页面里手写响应类型。
- 把规约作为前端唯一事实来源，并接入 `AGENTS.md`、OpenSpec context 与项目宪法。
- 迁移现有脚手架，修正 `HomeView` 对后端响应的解析，并补上必要的自动化测试。

## 非目标

- 不引入新的 UI 组件库、状态库或路由方案；继续保持 Vue 3.5 + TypeScript + Arco Design Vue + Pinia + Vue Router + TailwindCSS + Tiptap。
- 不实现具体业务功能（知识库列表、登录、编辑器页面等留给后续变更）。
- 不修改后端代码或 API 契约；只读取后端已生成的 OpenAPI 文档。
- 不强制每个功能目录创建全部子目录；前端空目录无法被 Git 跟踪，只有实际用到的目录才创建。
- 不改变 Arco 负责组件外观、Tailwind 只负责布局与间距的既有基线。

## 采用的方式

### 方式一：功能优先（已选）

按业务功能建立目录，功能内部自带视图、组件、状态、请求、类型等子目录，跨模块复用能力显式提升到 `src/shared/`：

```text
src/
├── main.ts                  应用入口：创建 app、安装插件
├── App.vue                  根组件：只承载 RouterView
├── router/
│   └── index.ts             路由声明与聚合，不放页面组件
├── features/
│   └── home/                业务功能，以 kebab-case 命名
│       ├── views/           页面级组件，由路由直接渲染
│       ├── components/      仅该功能内部复用的组件
│       ├── stores/          该功能专属 Pinia store
│       ├── api/             该功能专属请求封装
│       ├── composables/     该功能专属组合式逻辑
│       └── types/           该功能专属类型
├── shared/
│   ├── api/
│   │   ├── client.ts        统一 fetch + Result 解包
│   │   └── generated/       由 OpenAPI 生成的类型，禁止手改
│   ├── components/          真正跨功能复用的纯展示组件
│   ├── composables/         跨功能复用且无业务语义的组合式函数
│   ├── stores/              跨功能共享状态
│   ├── types/               跨功能共享类型
│   └── utils/               无状态通用工具
└── styles/
    └── main.css             Tailwind 入口与全局样式
```

优点：业务功能内聚，新增/删除功能时影响范围清晰；与后端“模块优先”治理语言一致；跨功能依赖有唯一合法落点 `shared/`。代价：同名目录分散，IDE 需要按功能检索；某个类型是否该提升到 `shared` 需要 review 判断。

### 方式二：技术层优先

全局按 `views/`、`components/`、`stores/`、`api/`、`services/`、`types/`、`composables/` 分层。优点是查找同类文件方便；缺点是业务功能散落多处，删除一个功能要在多个顶层目录里翻找，长期会重新引入“乱放”问题。与本次意图不符，不采用。

### 方式三：最小约束

保留现有平铺结构，只补命名和禁止事项。改动最小，但没有物理边界，`features` 之间依然可以随意互相 import，约束弱。不采用。

## 关键设计决策

### 决策一：前端“MVC”的对应关系

Vue 3 没有后端意义上的 `controller/service/dao/entity`。本规约采用如下对应：

- `views/` + `components/` 是 View：只负责渲染与用户事件转发，不直接写 fetch，不承载复杂业务规则。
- `stores/` 是状态与业务编排：Pinia store 保存页面级/跨页面状态，调用 `api/` 并暴露可订阅状态；它不是后端 Service，不应该变成全局万能工具类。
- `composables/` 是页面级交互编排：封装生命周期、表单、列表筛选等可复用交互逻辑；跨功能复用且无业务语义时提升到 `shared/composables/`。
- `api/` 是请求边界：只负责调用路径、参数组装、响应解包；不允许在页面里直接 `fetch`。
- `types/` 是数据契约：业务响应类型来自 `shared/api/generated/`，功能内部类型放本功能 `types/`。

### 决策二：依赖方向

- `features/<feature>/**` 可以依赖本功能内部任意层、依赖 `shared/**`、依赖第三方库。
- `features/A/**` 禁止直接 import `features/B/**`。B 要被 A 使用时，必须把契约或复用能力显式提升到 `shared/`，并保持语义中立。
- `shared/**` 禁止 import 任何 `features/**`。
- `router/index.ts` 只允许 import 各功能的 `views/`，不允许写业务判断或内联页面组件。
- `main.ts` 只做装配，不写业务逻辑。

### 决策三：统一 API 边界与 Result 解包

- `src/shared/api/client.ts` 是唯一允许直接调用 `fetch` 的业务请求入口。
- 客户端 MUST 读取后端 `Result` 信封：`code === 0` 返回 `data`；`code !== 0` 抛出带 `code` 与 `message` 的 `ApiError`；HTTP 非 2xx 也抛出同一错误类型。
- 业务功能通过 `features/<feature>/api/` 调用客户端，页面/store 不直接处理 `code/message/data`。
- API 类型由后端 OpenAPI 生成，放在 `src/shared/api/generated/`，生成目录禁止手改；生成脚本使用 `openapi-typescript`，默认读取本地后端 `/v3/api-docs`，生成物纳入版本控制。
- 当前 `HomeView.vue` 中手写的 `{ service: string; status: string }` 响应类型必须移除，改为使用生成类型或由生成类型派生的功能类型。

### 决策四：样式与组件边界

- Arco Design Vue 负责组件外观；TailwindCSS 只负责布局、间距与响应式排版。
- 禁止用 Tailwind 覆盖 Arco 组件内部样式；需要改外观时通过 Arco 的 props、slots 或主题配置。
- 全局样式只放 `src/styles/main.css`；功能专属样式就近放对应功能目录，不散落到公共 CSS。

### 决策五：规约单一来源与治理接入

- 新建 `docs/governance/frontend-conventions.md` 作为前端规约唯一事实来源。
- `AGENTS.md` 的“项目约定”增加强制引用：前端编码须遵循该文件。
- `openspec/config.yaml` 的 context 增加同一引用，使所有后续工件对齐。
- `docs/governance/constitution.md` 增加原则性条款，只引用文档、不复制细节。
- 本次变更通过 OpenSpec 变更 `004-frontend-conventions` 管理；实现完成后归档并将增量规范合入 `openspec/specs/tech-stack/spec.md`。

### 决策六：脚手架迁移与测试

- `src/views/HomeView.vue` → `src/features/home/views/HomeView.vue`。
- `src/api/index.ts` → `src/shared/api/client.ts`，改为统一 `Result` 解包。
- `src/stores/index.ts` → `src/shared/stores/app.ts`，因为 `app.title` 是跨功能共享状态。
- `src/router/index.ts` 改为 import 新路径。
- 新增 `src/features/home/api/homeApi.ts` 与必要的生成类型。
- 为验证行为变化，引入 Vitest + @vue/test-utils + jsdom；测试覆盖：
  - `client.ts` 在 `code=0` 时返回 `data`，在 `code!=0` 或 HTTP 错误时抛出 `ApiError`。
  - `HomeView` 在 store 有标题、后端状态返回时正确渲染。
- TDD 顺序：先写失败测试，再迁移代码；完成后运行 `npm run test`、`npm run build`、`npm run typecheck`。

## 风险与取舍

- **[生成类型依赖后端可用]** 生成脚本需要后端 `/v3/api-docs` 可访问；Mitigation：生成物纳入版本控制，日常开发无需每次重新生成。
- **[功能边界判断主观]** 某个组件是否该进 `shared` 可能有争议；Mitigation：规则明确“只有真正跨功能复用才提升”，code review 时检查 `shared` 不反向依赖 `features`。
- **[迁移触碰现有可运行页面]** HomeView 解析逻辑变更可能引入回归；Mitigation：先写失败测试，再迁移，并用 build/typecheck/test 三重验证。
- **[新增测试工具链]** 前端目前没有测试框架；Mitigation：只引入 Vitest 最小组合，不引入 E2E。

## 留给实现者

- OpenSpec `004-frontend-conventions` 的 proposal / delta spec / design / tasks 按本设计展开。
- 具体的 `ApiError` 字段与错误文案可由实现者在测试中确定，但 MUST 保留 `code` 与 `message`。
- 生成脚本的 npm script 名称、输出文件名由实现者确定，但生成目录 MUST 位于 `src/shared/api/generated/`。
- 组件级测试使用浅渲染还是真实 Arco 组件，由实现者按测试稳定性决定；不得通过断言 mock 本身来证明行为。

## Builder check 后补充的实现口径

- **API 生成来源**：实现阶段允许启动本地后端（沿用 `DB_PASSWORD=root123`）访问 `http://localhost:8080/v3/api-docs` 生成类型；生成物必须提交到版本控制，后续开发不依赖每次启动后端。
- **规则执行方式**：本次只做文档规约 + review checklist，不引入 ESLint import-boundary 规则或自定义依赖检查脚本；自动化强制留给后续独立变更。
- **CI 范围**：本次不新增或修改 CI 工作流；验收口径中的命令在本地执行并记录证据，CI 门禁仍按项目现有待办处理。

## 验收口径

- `docs/governance/frontend-conventions.md` 覆盖目录结构、职责映射、依赖方向、API 边界、样式边界与检查清单。
- `AGENTS.md`、`openspec/config.yaml`、`docs/governance/constitution.md` 均只引用前端规约，不复制细节。
- `npm run test`、`npm run typecheck`、`npm run build` 全部通过。
- 手动确认 `HomeView` 能正确显示后端 `data.service` 与 `data.status`，且不再手写响应类型。
- `openspec validate --all` 通过，变更归档后主规范合入前端规约要求。
