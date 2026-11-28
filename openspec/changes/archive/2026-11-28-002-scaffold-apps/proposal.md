# Proposal

## Why

`tech-stack` 规范已归档，但 `my-doc-backend/` 与 `my-doc-frontend/` 仍是占位目录，无法启动开发。需要初始化两个可运行脚手架并准备本地数据库，为后续业务变更提供开发基础。

## What Changes

- 创建 `my-doc-backend/` Spring Boot 3.5.16 模块化单体脚手架（Java 21 + Maven），按 `common` / `gateway` / `auth` / `business` / `ai` 分包。
- 集成 PostgreSQL 驱动、springdoc-openapi 2.8.x、Spring Security + JWT 依赖；数据库密码改为环境变量注入。
- 创建 `my-doc-frontend/` Vue 3.5 + TypeScript 脚手架（Vite 8），集成 Arco Design Vue、Pinia、Vue Router 5、TailwindCSS 4、Tiptap 3；配置 `/api` 代理。
- 在本地 PostgreSQL 18.7 初始化数据库 `my-doc`。
- 更新 README 与 `.gitignore` 反映新目录与安全约定。

本变更是纯脚手架落地，不引入新的系统行为规范（行为契约由已归档的 `tech-stack` 规范承载），故设置 `skip_specs: true`。

## Capabilities

### New Capabilities

无（纯工程脚手架，无新增系统行为）。

### Modified Capabilities

无。

## Impact

- 新增 `my-doc-backend/` 与 `my-doc-frontend/` 两个可运行项目。
- 本地数据库新增 `my-doc`。
- 后续业务变更以这两个脚手架为起点。
