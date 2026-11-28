# Design

## Context

项目已完成 SDD + Harness + OpenSpec + Superpowers 治理骨架（见 `AGENTS.md`），但 `apps/web/` 与 `apps/api/` 仍是占位目录，尚无可运行代码。本变更锁定技术选型与工程约定，为后续业务变更提供一致基线。需求细节尚未展开，因此本设计只确定架构级决策，不涉及具体业务模型、表结构或接口清单。

## Goals / Non-Goals

**Goals:**
- 固定前后端与数据库的版本基线，使所有后续变更有共同起点。
- 确定 API 契约、认证、富文本存储与部署形态的单一事实来源。
- 以模块化单体组织第一版代码，为未来拆分微服务预留边界。

**Non-Goals:**
- 实现任何业务功能、具体数据表或接口（这些由后续变更承接）。
- 搭建微服务基础设施（网关、服务注册发现、分布式配置等）。
- 在本变更中初始化脚手架代码或引入第三方依赖。

## Decisions

### 后端：Java 21 + Maven + Spring Boot 3.5.16，模块化单体

选择 Java 21 与 Spring Boot 3.5.16 的组合：Java 21 是长期支持版本，Spring Boot 3.5 要求 Java 17+，组合稳定且团队熟悉。Maven 作为构建工具，依赖管理清晰。

**权衡**：3.5.16 是 3.5.x 最后一个 OSS 版本，免费安全支持已结束。选择坚守是团队熟悉度与依赖生态优先的结果，代价是需自行规划未来升级到 4.x。对比方案是采用 Spring Boot 4.2.0，版本更新但团队需要适配，本变更已明确不采用。

第一版用单体而非微服务：需求未稳，微服务会带来分布式复杂度而收益有限。代码按未来服务边界（`business` / `ai` / `auth`）划分模块，模块之间只通过接口交互，为后续拆分留缝。

### 前端：Vue 3.5 生态，组件与布局分工

Vue 3.5 + TypeScript 提供类型安全的组件开发；Pinia 管理状态、Vue Router 管理路由；Arco Design Vue 提供企业风格组件库，TailwindCSS 补足布局能力，Tiptap 提供富文本编辑。

**权衡**：Arco 与 Tailwind 都涉及样式，存在冲突风险。约定 Arco 负责组件外观、Tailwind 仅负责布局与间距，避免用 Tailwind 覆盖 Arco 组件内部样式。

### 数据库：PostgreSQL 18.7

PostgreSQL 18.7 是当前稳定版本（2026-11-12 发布），修复了多个安全漏洞。作为关系型数据库，能同时满足知识库的结构化数据与 Tiptap JSON 文档存储需求（JSON/JSONB 类型）。

### API 契约：springdoc-openapi 2.8.x

后端用 springdoc-openapi 生成 OpenAPI 3.1 文档。版本必须与 Spring Boot 3.5.x 匹配（2.8.x）；3.x 仅支持 Spring Boot 4，混用会导致启动失败。

契约以生成的 OpenAPI 文档为单一事实来源，前端据此生成 TypeScript 类型，避免手工维护重复副本导致的前后端漂移。Swagger UI 作为可交互文档入口，但生产环境须按 profile 关闭或加认证保护。

选择 springdoc 而非已过时的 Springfox：后者停留在 Swagger 2 与 `javax` 命名空间，不兼容 Spring Boot 3 的 `jakarta`。

### 认证：Spring Security + JWT，独立模块演进为 doc-auth

采用无状态 JWT 认证，适合前后端分离且便于未来服务拆分。登录、签发、刷新与用户管理集中在单体内的独立认证模块，通过接口对外提供能力。

未来拆分时引入独立 `doc-auth` 服务负责登录与令牌签发；`doc-gateway` 只做路由、JWT 验签与限流，不承担用户管理职责。这样网关保持薄层，认证作为独立有界上下文可独立演进与扩容。对比方案是把认证融合进网关，会让网关承担业务逻辑、难以独立演进，已明确不采用。

### 富文本内容：JSON 持久化

Tiptap 的 `getJSON()` 输出以 JSON 格式存入 PostgreSQL 的 JSON/JSONB 字段。相比 HTML 字符串，JSON 结构化便于后续做内容检索、版本比较，以及为未来 `doc-ai` 模块提供可解析的输入。

### 部署：前后端分离

前端构建为静态资源由 Nginx 独立托管，后端以独立 jar 运行，通过 API 地址配置连接不同环境。这样未来拆分微服务时前端无需改动。

## Risks / Trade-offs

- **[Spring Boot 3.5.16 OSS 支持已结束]** → 无免费安全补丁；Mitigation：记录升级到 4.x 的计划，依赖升级时评估兼容性，敏感依赖单独跟踪漏洞公告。
- **[springdoc 版本匹配严格]** → 3.5.x 配 2.8.x，误用 3.x 会启动失败；Mitigation：在脚手架创建时就锁定版本并在 CI 中校验依赖解析。
- **[Arco 与 Tailwind 样式冲突]** → 可能出现组件样式被覆盖；Mitigation：遵守职责分工约定，Code Review 时检查 Tailwind 是否用于组件内部样式。
- **[单体模块边界可能被侵蚀]** → 模块间直接调用实现会让未来拆分困难；Mitigation：Code Review 检查跨模块只走接口，禁止直接依赖实现类。
- **[JWT 无状态撤销困难]** → 令牌签发后难以主动失效；Mitigation：设置合理过期时间，未来可引入令牌黑名单或短时令牌 + 刷新机制（后续变更决定）。

## Migration Plan

本变更为基线锁定，不涉及线上系统迁移。实施阶段依次完成：

1. 按本设计创建后端与前端脚手架（后续 apply 阶段执行）。
2. 在 `docs/governance/constitution.md` 的待补充条款中填入本变更确定的技术基线。
3. 后续业务变更均以本基线为前提；若需变更版本或约定，须新建 OpenSpec 变更并说明迁移路径。

回滚策略：本变更在归档前不改动现有代码；若需放弃，删除该变更目录即可，不影响仓库现有内容。

## Open Questions

无。所有影响规格与任务分解的决策均已确定；具体业务模型、表结构与接口细节属于后续业务变更，不在本变更范围内。
