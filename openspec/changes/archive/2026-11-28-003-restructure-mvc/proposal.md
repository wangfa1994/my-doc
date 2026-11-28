# Proposal

## Why

后端脚手架目前只有模块级空包，缺少明确的分层职责边界。开发业务功能前需要约定每个模块内部的组织方式，避免各人随意放置代码导致 controller、service、dao、entity 混杂，未来拆分微服务时难以切割。

## What Changes

- 每个业务模块（`auth` / `business` / `ai` / `gateway`）内部统一建立 `controller` / `service` / `dto` / `dao` / `entity` 五层子包；`dto` 承载模块内传输与跨模块接口数据，避免共享 entity。
- 配置类统一放 `config` 包：模块专属配置放模块内 `config` 子包，跨模块全局配置放与 `auth`/`ai` 同层的 `com.mydoc.config`。现有 `SecurityConfig` 移入 `gateway/config`。
- 现有 `HealthController` 从 `gateway` 根包移入 `gateway/controller`。
- 在 `common` 下新增 `util` 工具包，集中放置跨模块通用工具；每个子包用 `package-info.java` 标注职责与边界。
- 新增统一响应封装 `Result<T>（code / message / data）`与全局异常处理，所有业务 API 统一返回该结构。
- 保持模块边界不变：模块之间仍仅通过接口或契约交互，五层结构是模块**内部**的组织方式，不改变已归档的服务拆分路径。
- 新建 `docs/governance/backend-conventions.md` 作为后端编码约定的唯一事实来源；在 `AGENTS.md`、`openspec/config.yaml` context 与项目宪法中增加引用，使后续所有变更的编码自动遵循这些规范。

## Capabilities

### New Capabilities

无。

### Modified Capabilities

- `tech-stack`: 新增"后端分层架构"、"配置类归属"与"统一响应格式"需求，约束模块内五层组织、dto/config/util 归属与 API 返回值结构。

## Impact

- 调整 `my-doc-backend/src/main/java/com/mydoc/` 下的包结构与两个现有类的位置。
- 更新 `openspec/specs/tech-stack/spec.md`（归档时合入）。
- 新增 `docs/governance/backend-conventions.md`；更新 `AGENTS.md`、`openspec/config.yaml`、`docs/governance/constitution.md`。
- 不影响 API 契约、数据库、前端或已归档的服务边界规范。
