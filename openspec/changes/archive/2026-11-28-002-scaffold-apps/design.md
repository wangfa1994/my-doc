# Design

## Context

技术栈已由 `openspec/specs/tech-stack/spec.md` 锁定。本变更把规范落地为可运行的脚手架，并完成本地数据库准备。所有版本选择必须与该规范一致。

## Goals / Non-Goals

**Goals:**
- 后端与前端脚手架可编译、可构建、可启动。
- 后端能连接本地 `my-doc` 数据库，并提供健康检查与 OpenAPI 文档。
- 凭据不写入版本库。

**Non-Goals:**
- 实现任何业务功能、认证逻辑或数据表（由后续业务变更承接）。
- 创建微服务基础设施。

## Decisions

### 后端：Spring Boot 3.5.16 模块化单体

用 `spring-boot-starter-parent` 3.5.16 + Java 21 + Maven。按 `common` / `gateway` / `auth` / `business` / `ai` 分包，每个包以 `package-info.java` 标注职责与演进边界。

集成 `spring-boot-starter-web` / `security` / `data-jpa` / `validation` / `actuator`、PostgreSQL 驱动、springdoc-openapi 2.8.17（与 Boot 3.5.x 兼容）、jjwt 0.12.6。

数据库密码用 `${DB_PASSWORD}` 环境变量注入，不在配置文件写死。`application.yml` 的 `prod` profile 关闭 OpenAPI 端点。

`gateway` 包提供 `SecurityConfig`（无状态、放行文档与健康端点）与 `HealthController`（根路径健康检查）。

### 前端：Vue 3.5 + Vite 8 + Tailwind 4

依赖：Vue 3.5.46、Arco Design Vue 2.59、Pinia 4.1、Vue Router 5.5、Tiptap 3.35、TailwindCSS 4.3（`@tailwindcss/vite` 插件）。

**版本决策**：Vite 8.4（而非 6.x）——`vue-router` 5.5 要求 Vite `^7.3 || ^8`；Node 24 满足 Vite 8 的引擎要求。TypeScript 用稳定的 5.9.3（vue-tsc 3.3 要求 `>=5.0`，TS 7 与 vue-tsc 存在兼容风险）。`@vitejs/plugin-vue` 6.0.11 兼容 Vite 8。

`vite.config.ts` 配置 `/api` 代理到后端 8080，开发环境用 `VITE_API_TARGET` 覆盖。`src/api/index.ts` 只做通用封装，不手工维护端点与类型副本（类型由 OpenAPI 生成，符合 `tech-stack` 规范）。

样式分工：Arco 负责组件外观，Tailwind 仅用于布局与间距（`main.css` 只 `@import "tailwindcss"`）。

### 数据库

在 `/Library/PostgreSQL/18`（psql 18.7）上创建数据库 `my-doc`，用户 `postgres`。JPA `ddl-auto: validate`——表结构由后续带 `COMMENT` 的 migration 管理。

## Risks / Trade-offs

- **[Spring Boot 3.5.16 OSS 支持已结束]** → 记录升级 4.x 的计划；本变更遵循已归档的 `tech-stack` 规范，不自行改版本。
- **[前端构建包体积较大]** → 首版含完整 Arco 与 Tiptap，构建警告 chunk > 500kB；Mitigation：后续业务变更按需引入 Arco 组件并做代码分割。
- **[脚手架未含认证实现]** → `SecurityConfig` 仅放行文档端点、其余要求认证，但尚无 JWT 过滤器；Mitigation：认证模块由后续变更实现，当前不影响启动与文档访问。

## Migration Plan

1. 创建两个项目目录与配置文件。
2. 前端 `npm install` + `npm run build` 验证。
3. 后端 `mvn compile` + `mvn spring-boot:run` 验证，确认数据库连接与健康端点。
4. 本地创建 `my-doc` 数据库。

回滚：删除两个项目目录并 drop 数据库即可；不影响已有治理结构。

## Open Questions

无。所有版本与配置决策均由已归档的 `tech-stack` 规范约束。
