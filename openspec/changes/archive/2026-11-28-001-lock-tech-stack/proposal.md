# Proposal

## Why

知识库项目此前仅完成治理骨架初始化，技术栈尚未确定，无法开始业务实现。需要先锁定前后端与数据库的版本基线及关键工程约定，作为后续所有变更的共同起点，避免各模块自行选型导致分裂。

## What Changes

- 确定后端基线：Java 21 + Maven + Spring Boot 3.5.16，第一版为单体应用，模块按未来服务边界划分。
- 确定前端基线：Vue 3.5 + TypeScript + Arco Design Vue + Pinia + Vue Router + TailwindCSS + Tiptap。
- 确定数据库基线：PostgreSQL 18.7。
- 确立 API 契约机制：后端用 springdoc-openapi 2.8.x 生成 OpenAPI 3.1 文档，前端据此生成 TypeScript 类型。
- 确立认证方案：Spring Security + JWT；第一版为单体模块，未来拆分为独立 `doc-auth` 服务，`doc-gateway` 只做路由与 JWT 验签。
- 确立部署与协作约定：前后端独立部署；Arco 负责组件、Tailwind 负责布局；Tiptap 内容以 JSON 格式存储。
- 记录演进路径：单体 → 微服务（`doc-gateway` / `doc-auth` / `doc-business` / `doc-ai`），本变更仅锁定方向，不实现拆分。

## Capabilities

### New Capabilities

- `tech-stack`: 定义项目技术栈基线、工程约定与单体到微服务的演进约束，作为后续所有变更必须对齐的外部可见约束。

### Modified Capabilities

无。

## Impact

- 影响 `apps/web/` 与 `apps/api/` 的脚手架选型与目录结构。
- 影响 `docs/governance/constitution.md` 待补充条款（技术选型部分）。
- 影响后续所有变更：API 契约、认证、数据库与富文本内容格式须与本基线一致。
- 不涉及现有线上系统（项目尚无业务代码）。
