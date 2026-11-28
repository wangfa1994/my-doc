# 前端编码约定

> 本文件是前端代码组织、依赖方向与 API 边界约定的**唯一事实来源**。
> `AGENTS.md`、`openspec/config.yaml` 与项目宪法只引用本文件，不复制具体规则。
> 前端编码、设计、任务与审查均须遵循本文件；变更本文件必须通过 OpenSpec 变更流程。

## 1. 适用范围

适用于 `my-doc-frontend/src/` 下的全部生产代码、测试代码以及后续新增的前端功能。

## 2. 功能优先的目录结构

前端采用**功能优先**组织，业务功能以 kebab-case 命名并放在 `src/features/<feature>/`：

```text
src/
├── main.ts                  应用入口：创建 app、安装插件
├── App.vue                  根组件：只承载 RouterView
├── router/
│   └── index.ts             路由声明与聚合，不放页面逻辑
├── features/
│   └── home/                业务功能示例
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

只创建实际用到的子目录，不强制空目录凑齐；前端空目录无法被 Git 跟踪，禁止用 `.gitkeep` 制造噪音。

## 3. 前端“MVC”的职责映射

Vue 3 不照搬后端 MVC，按下列职责划分：

- `views/`：页面级组件，由路由直接渲染；只负责界面结构与用户事件转发。
- `components/`：功能内部复用组件；不得直接发请求，不承载复杂业务规则。
- `stores/`：Pinia store，保存页面级或跨页面状态，调用 `api/` 并暴露可订阅状态；不得变成全局万能工具类。
- `composables/`：生命周期、表单、列表筛选等页面级交互编排；跨功能复用且无业务语义时提升到 `shared/composables/`。
- `api/`：请求边界，只负责路径、参数组装与响应解包；页面与组件不得直接 `fetch`。
- `types/`：功能专属类型；业务响应类型从 `shared/api/generated/` 派生，禁止手写重复副本。
- `router/`：只声明路由与页面 import，不写业务判断或内联页面组件。
- `main.ts`：只做应用装配，不写业务逻辑。

## 4. 依赖方向

- `features/<feature>/**` 可以依赖本功能内部任意层、`shared/**` 与第三方库。
- `features/A/**` **禁止**直接 import `features/B/**`。B 需要被 A 使用时，必须把契约或复用能力提升到 `shared/`，并保持语义中立。
- `shared/**` **禁止** import 任何 `features/**`。
- `router/` 只允许 import 各功能的 `views/`。
- 跨功能复用必须显式提升；不允许通过相对路径绕过 `shared/`。

## 5. API 边界与统一响应

- `src/shared/api/client.ts` 是唯一允许直接调用 `fetch` 的业务请求入口。
- 客户端 MUST 按后端 `Result(code, message, data)` 解析响应：`code === 0` 返回 `data`；`code !== 0` 抛出携带 `code` 与 `message` 的 `ApiError`；HTTP 非 2xx 也抛出 `ApiError`。
- 业务功能通过自身 `features/<feature>/api/` 调用客户端，页面/store 不直接处理 `code/message/data`。
- API 类型由后端 OpenAPI 生成，放在 `src/shared/api/generated/`，生成目录禁止手改；生成物纳入版本控制。
- 业务代码 MUST NOT 手写后端业务响应类型；需要从生成类型派生时，在功能 `types/` 或 `api/` 中派生。

## 6. 样式与组件边界

- Arco Design Vue 负责组件外观；TailwindCSS 只负责布局、间距与响应式排版。
- 禁止用 TailwindCSS 覆盖 Arco 组件内部样式；需要改变外观时通过 Arco 的 props、slots 或主题配置实现。
- 全局样式只放 `src/styles/main.css`；功能专属样式就近放对应功能目录，不散落到公共 CSS。

## 7. 测试约定

- 行为变更必须先写失败测试，再写生产代码；至少覆盖 API 响应解包的成功、业务错误、HTTP 错误三类情况。
- 测试只 mock 外部边界（如 fetch、慢依赖），不通过断言 mock 本身证明行为。
- 组件测试应验证真实渲染结果，测试工具代码只放测试目录，不进入生产代码。

## 8. 前端编码检查清单

提交前端变更前后逐项检查：

- [ ] 新增功能位于 `src/features/<feature>/`，文件按 views/components/stores/api/composables/types 职责放置。
- [ ] 没有 `features/A/**` 直接 import `features/B/**`。
- [ ] `shared/**` 没有 import 任何 `features/**`。
- [ ] 跨功能复用能力已提升到 `shared/`，而不是从其他功能内部直接引用。
- [ ] 只有 `shared/api/client.ts` 直接调用 `fetch`；页面与组件没有直接请求。
- [ ] 业务 API 按 `Result` 解包，`code=0` 才使用 `data`，错误统一为 `ApiError`。
- [ ] 业务响应类型从 `src/shared/api/generated/` 派生，没有手写重复副本。
- [ ] Arco 负责组件外观，TailwindCSS 只负责布局与间距，没有覆盖 Arco 内部样式。
- [ ] 新增或修改的行为有先失败后通过的自动化测试覆盖。
