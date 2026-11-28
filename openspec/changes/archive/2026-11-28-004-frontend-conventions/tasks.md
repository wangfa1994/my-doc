# Tasks

## 1. OpenSpec 工件

- [x] 1.1 创建 `004-frontend-conventions` 变更骨架。
- [x] 1.2 写 proposal，说明 Why、What Changes、Capabilities 与 Impact。
- [x] 1.3 写 delta spec，新增前端目录与职责边界、前端 API 边界、前端样式与组件边界三条需求。
- [x] 1.4 写 design 与 tasks。
- [x] 1.5 运行 `openspec validate 004-frontend-conventions --strict`，验证工件完整。

## 2. 规约固化

- [x] 2.1 新建 `docs/governance/frontend-conventions.md`，覆盖目录、职责、依赖方向、API 边界、样式边界与检查清单。
- [x] 2.2 在 `AGENTS.md` 项目约定中增加前端规约强制引用。
- [x] 2.3 在 `openspec/config.yaml` context 增加前端规约引用。
- [x] 2.4 在宪法中增加原则性条款，只引用文档、不复制细节。

## 3. 测试工具链与 API 客户端

- [x] 3.1 安装 Vitest、@vue/test-utils、jsdom，添加 `test` 脚本与 `vitest.config.ts`。
- [x] 3.2 写失败测试：`apiClient` 在 `code=0` 返回 `data`。
- [x] 3.3 写失败测试：`code!=0` 抛出携带 code/message 的 `ApiError`。
- [x] 3.4 写失败测试：HTTP 非 2xx 抛出 `ApiError`。
- [x] 3.5 实现 `src/shared/api/client.ts`，使三个测试通过。

## 4. OpenAPI 类型生成

- [x] 4.1 安装 `openapi-typescript`，添加 `generate:api` 脚本。
- [x] 4.2 启动本地后端生成 `src/shared/api/generated/schema.d.ts`。
- [x] 4.3 运行 `npm run typecheck`，验证生成类型可用。

## 5. 脚手架迁移

- [x] 5.1 写失败组件测试：首页显示 store 标题与后端状态。
- [x] 5.2 创建 `src/shared/stores/app.ts`，迁移 `useAppStore`。
- [x] 5.3 创建 `src/features/home/api/homeApi.ts`，从生成类型派生 `HomeStatus` 并调用 `apiClient`。
- [x] 5.4 把 `HomeView.vue` 移到 `src/features/home/views/`，更新 import 与 Result 解析。
- [x] 5.5 更新 `src/router/index.ts`，删除旧 `api/`、`stores/`、`views/` 文件。

## 6. 验证

- [x] 6.1 运行 `npm run test`，验证全部通过。
- [x] 6.2 运行 `npm run typecheck` 与 `npm run build`，验证退出码 0。
- [x] 6.3 人工确认首页显示 `my-doc-backend UP`，且无 fetch/类型错误。
- [x] 6.4 运行 `openspec validate --all`，验证全部通过。

## 7. 归档与提交

- [x] 7.1 同步 delta spec 到 `openspec/specs/tech-stack/spec.md`。
- [x] 7.2 归档变更为 `2026-11-28-004-frontend-conventions`。
- [x] 7.3 最终验证并创建唯一提交 `004-frontend-conventions`。
