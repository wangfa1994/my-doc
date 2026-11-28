# Tasks

## 1. 后端脚手架

- [x] 1.1 创建 `my-doc-backend/` Spring Boot 3.5.16 + Java 21 + Maven 项目，按 `common`/`gateway`/`auth`/`business`/`ai` 分包并验证 `mvn compile` 通过（8 个 class 文件，EXIT=0）。
- [x] 1.2 集成 PostgreSQL 驱动、springdoc-openapi 2.8.17、Spring Security + JWT 依赖并验证后端启动日志显示 HikariPool 连接 PostgreSQL 18.7。
- [x] 1.3 实现 `SecurityConfig`（无状态放行文档/健康端点）与 `HealthController`，并验证 `GET /` 返回 `{"service":"my-doc-backend","status":"UP"}`、`/actuator/health` 为 UP、`/v3/api-docs` 返回 200。
- [x] 1.4 将数据库密码改为 `${DB_PASSWORD}` 环境变量注入并验证配置文件中无明文密码。

## 2. 前端脚手架

- [x] 2.1 创建 `my-doc-frontend/` Vue 3.5 + TypeScript + Vite 8 项目，集成 Arco Design Vue、Pinia、Vue Router 5、TailwindCSS 4、Tiptap 3 并验证 `npm install` 成功（169 包）。
- [x] 2.2 配置 `/api` 代理与环境变量，并验证 `VITE_API_TARGET` 可在构建时被读取。
- [x] 2.3 遵守 Arco/Tailwind 样式分工，并验证 `main.css` 仅含 Tailwind import、组件外观由 Arco 提供。
- [x] 2.4 验证 `npm run build` 通过（vue-tsc 无错误，vite 构建 654 模块成功）。

## 3. 数据库与文档

- [x] 3.1 在本地 PostgreSQL 18.7 创建数据库 `my-doc` 并验证 `SELECT current_database()` 返回 `my-doc`。
- [x] 3.2 更新 README 与 `.gitignore` 反映新目录结构与凭据安全约定，并验证 README 无明文密码、`.gitignore` 含 target/ 与 application-local.yml。

## Workflow follow-up

- 本变更仅搭建可运行脚手架，业务功能、认证实现与数据库 migration 由后续业务变更承接。
- 归档后 `tech-stack` 规范不变（本变更 skip_specs，无 delta spec）。
