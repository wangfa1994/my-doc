# API 后端

知识库后端服务。技术栈已锁定（见 `openspec/specs/tech-stack/spec.md`）：

- **Java 21** + **Maven** + **Spring Boot 3.5.16**
- **PostgreSQL 18.7**
- **springdoc-openapi 2.8.x** 生成 OpenAPI 3.1 契约文档
- **Spring Security + JWT** 无状态认证

## 架构约束

第一版为**模块化单体**，按未来服务边界组织模块：`doc-gateway` / `doc-auth` / `doc-business` / `doc-ai`。模块间仅通过接口交互，为后续拆分为微服务预留边界。认证逻辑集中在独立模块，未来提取为 `doc-auth` 服务；网关阶段只做路由、JWT 验签与限流。

## 待细化（由后续 OpenSpec 变更承接）

- 具体目录结构与包命名
- 数据模型与 migration（须带 `COMMENT`）
- API 契约细节与错误约定
- 测试框架、覆盖率与 CI 门禁

当前不创建脚手架代码。所有实现遵循 `AGENTS.md` 与 `docs/governance/constitution.md`。
