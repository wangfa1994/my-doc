# Proposal

## Why

项目已完成产品调研、总纲 PRD 与需求文档规范，但「需求文档规范」尚未在治理结构中登记，后续每一期的细节需求文档缺少统一写作标准的权威引用，导致设计与开发无章可循。

## What Changes

- 新增 `docs/governance/requirement-conventions.md`：每期细节需求文档的写作规范（章节结构、4 条核心原则、验收标准写法、OpenSpec 映射、DoD、附录骨架）。
- 修改 `docs/governance/constitution.md`：新增「第十条 —— 需求文档规范单一来源」。
- 修改 `AGENTS.md`：项目约定新增「需求文档规范」一条，与后端/前端规范并列。
- 修改 `openspec/config.yaml`：context 新增需求文档规范引用。

## Capabilities

### New Capabilities

无（纯治理 / 文档变更，不涉及系统行为，`skip_specs: true`）。

### Modified Capabilities

无。

## Impact

- 影响文件：`docs/governance/requirement-conventions.md`（新增）、`docs/governance/constitution.md`、`AGENTS.md`、`openspec/config.yaml`。
- 无代码、无 API、无依赖变更。
