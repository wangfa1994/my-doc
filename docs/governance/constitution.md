# 项目宪法（Constitution）

> 本项目的最高治理原则。所有规范、设计、任务与代码实现都必须与之对齐。
> 修改本文件需经人类伙伴明确确认，并在 OpenSpec 中登记为一次变更。
> 状态：v0.4.0 —— 技术栈已锁定（见 `openspec/specs/tech-stack/spec.md`），以下为强制原则与技术基线。

## 第一条 —— 规范驱动（Spec First）

- 任何行为变更必须先有 OpenSpec 变更工件（`proposal.md` / `specs/` / `design.md` / `tasks.md`），再写代码。
- `openspec/specs/` 是系统"当前应如何表现"的单一事实来源；`openspec/changes/` 是"正在变更什么"的增量。
- 计划、任务、实现三者必须可相互追溯；实现完成后通过归档更新主规范。

## 第二条 —— 先对齐，后构建

- 新功能先 `brainstorming` 厘清意图与边界；Bug 先 `systematic-debugging` 定位根因。
- 设计未确认前不得进入实现；提案阶段只产出规划工件。

## 第三条 —— 测试驱动（Test-Driven）

- 实现强制 RED → GREEN → REFACTOR：先写失败测试，再写最小实现，最后重构。
- 测试先行于功能代码；删除在任何测试之前编写的生产代码。
- 关键路径需有自动化测试覆盖，CI 中测试失败即阻断合并。

## 第四条 —— 简洁与克制（YAGNI / DRY）

- 只实现当前规范明确要求的功能，不做投机性抽象与过度设计。
- 重复逻辑必须抽象为单一来源；优先简单可读的方案。

## 第五条 —— 审查与证据（Evidence over Claims）

- 每个任务完成后经过代码审查；Critical 问题阻断继续。
- 声称"完成 / 已修复"前必须提供可复核证据（测试输出、命令结果、检查报告）。
- 简化性、可维护性、安全性是质量的组成部分，不得以"能跑"为唯一标准。

## 第六条 —— 治理可追溯

- 每次变更对应一个 OpenSpec 变更目录与 Git 提交；变更名保持一致。
- 变更名采用 `NNN-功能名`：`NNN` 为三位全局递增编号（从 `001` 起，只增不复用），功能名为 kebab-case 英文短描述；不使用下划线或中文。不要手写日期——归档时 CLI 会自动加 `YYYY-MM-DD-` 前缀，形成"日期 + 序号 + 功能"的归档目录名。
- skills 单一来源在 `.agents/skills/`，各 Harness 目录仅保留符号链接，不得分叉修改。
- 治理结构的调整（含本宪法）本身也走 OpenSpec 变更流程。

## 第七条 —— 设计文档与契约的单一来源

- `design.md` 记录**决策与理由**（为什么这样分表、字段的业务语义、为什么选这个 API 形态），不复制完整字段清单与 endpoint 清单。
- `openspec/specs/` 只描述**系统行为契约**（SHALL / MUST），不存放结构清单。
- 表结构以代码中的 migration / schema 文件为**单一事实来源**；每次表结构变更必须附带带 `COMMENT` 的 migration，每个表和每个非显然字段都要有注释说明业务语义。
- API 契约以 OpenAPI 文件为**单一事实来源**；`design.md` 只引用契约文件路径，并说明资源划分、鉴权与错误模型的决策。
- 提案阶段可在 `design.md` 中画拟议结构草稿；实现后必须将真相迁移到 schema / OpenAPI 文件，design 中只保留决策说明与路径引用。

## 第八条 —— 后端编码约定单一来源

- 后端代码组织与 API 响应约定以 `docs/governance/backend-conventions.md` 为唯一事实来源。
- 宪法、AGENTS.md、OpenSpec 配置与后续工件只引用该文档，不复制具体规则。

## 第九条 —— 前端编码约定单一来源

- 前端代码组织、依赖方向与 API 边界约定以 `docs/governance/frontend-conventions.md` 为唯一事实来源。
- 宪法、AGENTS.md、OpenSpec 配置与后续工件只引用该文档，不复制具体规则。

## 第十条 —— 需求文档规范单一来源

- 每期（一个功能模块）的细节需求文档以 `docs/governance/requirement-conventions.md` 为唯一写作规范。
- 宪法、AGENTS.md、OpenSpec 配置与后续工件只引用该文档，不复制具体规则。

## 技术基线（已锁定）

- 后端：Java 21 + Maven + Spring Boot 3.5.16；第一版为模块化单体，按 `doc-gateway` / `doc-auth` / `doc-business` / `doc-ai` 边界组织，模块间仅通过接口交互。
- 前端：Vue 3.5 + TypeScript + Arco Design Vue + Pinia + Vue Router + TailwindCSS + Tiptap；Arco 负责组件，Tailwind 仅负责布局与间距。
- 数据库：PostgreSQL 18.7；Tiptap 内容以 JSON 持久化。
- API 契约：springdoc-openapi 2.8.x 生成 OpenAPI 3.1 文档，作为 API 结构的单一事实来源，前端据此生成 TypeScript 类型。
- 认证：Spring Security + JWT；第一版为单体独立模块，未来拆为 `doc-auth` 服务，`doc-gateway` 只做路由、JWT 验签与限流。

## 待补充条款

- 目录结构（`apps/web` / `apps/api` / `packages/` 等）
- 测试框架、覆盖率阈值与 CI 门禁
- 安全、性能与可访问性基线
