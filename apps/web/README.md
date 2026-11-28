# Web 前端

知识库前端应用。技术栈已锁定（见 `openspec/specs/tech-stack/spec.md`）：

- **Vue 3.5** + **TypeScript**
- **Arco Design Vue**（组件）+ **Pinia**（状态）+ **Vue Router**（路由）
- **TailwindCSS**（布局与间距）+ **Tiptap**（富文本编辑）

## 工程约定

- **前后端分离**：前端构建为静态资源独立部署，通过 API 地址配置连接不同环境后端。
- **API 类型来源**：由后端 OpenAPI 3.1 文档生成，不手工维护重复副本。
- **样式分工**：Arco 负责组件外观，TailwindCSS 仅负责布局容器与间距，不覆盖 Arco 组件内部样式。
- **富文本内容**：Tiptap 输出以 JSON 格式持久化，不以 HTML 字符串存储。

## 待细化（由后续 OpenSpec 变更承接）

- 具体目录结构与路由约定
- 构建工具与版本锁定
- 测试框架与覆盖率要求

当前不创建脚手架代码。所有实现遵循 `AGENTS.md` 与 `docs/governance/constitution.md`。
