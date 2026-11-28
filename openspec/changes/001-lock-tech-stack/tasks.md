# Tasks

## 1. 治理文档对齐技术基线

- [ ] 1.1 将 `docs/governance/constitution.md` 待补充条款中的"前后端技术栈、语言版本与包管理器"替换为已锁定基线（Java 21 / Maven / Spring Boot 3.5.16；Vue 3.5 / TypeScript / Arco Design Vue / Pinia / Vue Router / TailwindCSS / Tiptap；PostgreSQL 18.7），并验证宪法中不再保留该项待补充占位。
- [ ] 1.2 将宪法待补充条款中的"具体技术栈下的 schema 工具、migration 机制与 OpenAPI 生成方式"更新为已确定约定（springdoc-openapi 2.8.x 生成 OpenAPI 3.1；Tiptap 内容以 JSON 持久化），并验证条款与实际选型一致。
- [ ] 1.3 在宪法中补充"第一版为模块化单体、按 doc-gateway / doc-auth / doc-business / doc-ai 边界组织，模块间仅通过接口交互"的演进约束，并验证条款与 spec 中"服务拆分演进路径"需求对应。

## 2. 前端与后端占位目录对齐

- [ ] 2.1 更新 `apps/api/README.md`，将其中的"技术栈待确认"改为已锁定后端基线与模块化单体约束，并验证文件不再含"待确认"字样。
- [ ] 2.2 更新 `apps/web/README.md`，将其中的"技术栈待确认"改为已锁定前端基线与 Arco/Tailwind 样式分工，并验证文件不再含"待确认"字样。

## 3. 工件与规范校验

- [ ] 3.1 运行 `openspec validate 001-lock-tech-stack`，验证变更工件结构与 spec delta 格式全部通过。
- [ ] 3.2 运行 `openspec status --change 001-lock-tech-stack`，验证四个工件（proposal / specs / design / tasks）均为 done。
- [ ] 3.3 逐条对照 spec 中的 Requirement 与本变更的 design/tasks，验证每条需求都有对应的设计决策或实现任务承接，无遗漏。

## Workflow follow-up

- 本变更仅锁定技术基线与工程约定，不创建脚手架代码；脚手架搭建与依赖引入由后续业务变更承接。
- 在所有任务完成并经代码审查后归档本变更，归档时 `tech-stack` spec 将合入 `openspec/specs/`，成为后续变更对齐的主规范。
- 归档后运行 `openspec validate --all` 确认主规范一致。
