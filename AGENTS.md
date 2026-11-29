# AGENTS.md — 项目治理总入口

> 本文件是本仓库对 AI 编码助手（Harness）的唯一权威入口约定。
> 适用于 CodeBuddy、Claude Code、Codex、Cursor 及任何读取 `AGENTS.md` / 共享 skills 的工具。
> 人类指令优先于本文件；本文件优先于工具默认行为。

---

## 1. 治理结构总览

本项目采用 **SDD + Harness + OpenSpec + Superpowers** 四层治理结构：

| 层 | 职责 | 落点 |
| --- | --- | --- |
| **SDD**（规范驱动开发） | 先对齐规范，再写代码；一切变更可追溯 | `docs/governance/constitution.md`、`openspec/` |
| **OpenSpec** | 规范与变更的单一事实来源（specs / changes / archive） | `openspec/`，由 `openspec` CLI 管理 |
| **Superpowers** | agent 必须遵守的开发方法论（头脑风暴、计划、TDD、审查、验证） | `.agents/skills/` 下的 15 个官方 core skills |
| **Harness** | 让各 AI 工具自动加载上述规则与 skills | `AGENTS.md` + 各工具 skills 链接（`.codebuddy/`、`.claude/`、`.codex/`、`.cursor/`） |

**单一来源原则**：skills 只维护在 `.agents/skills/`，各 Harness 目录中的条目均为指向它的符号链接。不要直接编辑链接副本。

---

## 2. 强制启动规则（每次会话必读）

1. **先检查 skill，再行动。** 收到任何任务时，先判断是否有相关 skill；哪怕只有 1% 的可能性，也必须先调用它，再回复或执行。相关 skill 不存在时才按默认行为处理。
2. **构建前先头脑风暴。** 用户说"做一个 X / 加个功能 / 修个 bug"时，不要立刻写代码：
   - 新功能 → 先 `brainstorming`，厘清真实意图与边界；
   - Bug → 先 `systematic-debugging`，定位根因；
   - 设计明确后才进入 `writing-plans` → `openspec-propose`。
3. **进入计划模式前**，若尚未头脑风暴，先执行 `brainstorming`。
4. **用户指令 > skills > 默认行为。** 仅当人类伙伴明确要求跳过某工作流时才可跳过。

调用 skill 时，先声明"Using [skill] to [purpose]"，再严格按 skill 内容执行；若 skill 带清单，逐项建立待办。

---

## 3. 标准工作流（SDD 主线）

```
头脑风暴 → OpenSpec 提案 → 设计/规范/任务 → 实现(TDD) → 代码审查 → 验证 → 归档
```

1. **探索 / 澄清**：`/openspec-explore` 或 `brainstorming` —— 在写任何代码前对齐"做什么、为什么"。
2. **提案**：`/openspec-propose <变更名>` —— 生成 `openspec/changes/<name>/` 下的 `proposal.md`、`design.md`、`specs/`、`tasks.md`。
   - ⚠️ 该阶段只产出规划工件，用户确认前不得改业务代码。
3. **实现**：用户明确说"开始 / go"后，用 `/openspec-apply-change` 执行 `tasks.md`。
   - 实现阶段强制遵循 `test-driven-development`：先写失败测试 → 最小实现 → 通过 → 提交。
   - 复杂任务优先 `subagent-driven-development` 或 `executing-plans`；需要并行时用 `dispatching-parallel-agents`。
4. **审查**：任务之间用 `requesting-code-review`；收到反馈用 `receiving-code-review`。Critical 问题阻断继续。
5. **验证**：完成前必须 `verification-before-completion` —— 有证据才声称完成。
6. **收尾**：用 `finishing-a-development-branch` 给出 merge / PR / keep / discard；用 `/openspec-archive-change` 归档变更并更新 `openspec/specs/`。

**阶段边界**：提案阶段不实现；实现阶段不自行改规范（用 `openspec-update-change`）；归档阶段才更新主规范。

---

## 4. Skill 索引

### Superpowers（方法论，`.agents/skills/<name>/SKILL.md`）
- `using-superpowers` — 会话启动时的 skill 发现与调用规则
- `brainstorming` — 构建前挖掘真实需求
- `writing-plans` / `executing-plans` — 细化计划与执行
- `test-driven-development` — RED/GREEN/REFACTOR
- `systematic-debugging` — 四阶段根因定位
- `verification-before-completion` — 完成前取证验证
- `requesting-code-review` / `receiving-code-review` — 审查与反馈
- `using-git-worktrees` / `finishing-a-development-branch` — 分支隔离与收尾
- `subagent-driven-development` / `dispatching-parallel-agents` — 多 agent 协作
- `writing-skills` / `diagnosing-superpowers` — 维护与诊断

### OpenSpec（变更管理，CLI 生成）
- `openspec-explore`、`openspec-propose`、`openspec-apply-change`、`openspec-update-change`、`openspec-sync-specs`、`openspec-archive-change`
- 调用形式因工具而异：`/openspec-propose`（CodeBuddy / Claude / Cursor）、`$openspec-propose`（Codex）。

---

## 5. 项目约定

- **语言**：规范与工件用中文（`openspec/config.yaml` 已设 `context: Language: zh`）；OpenSpec 结构标题与 SHALL/MUST 保留英文。
- **提交**：每个有意义的变更一个提交；提交信息与 `openspec/changes/` 中的变更名对应。
- **规范优先**：任何行为变更必须有对应 OpenSpec 变更；禁止"先写代码后补规范"作为常态。
- **证据优先**：声称"已修复 / 已完成"前，必须给出测试、命令输出或检查结果。
- **后端规范**：所有后端代码（含后续需求）必须遵循 `docs/governance/backend-conventions.md`；该文件是后端编码约定的唯一事实来源。
- **前端规范**：所有前端代码（含后续需求）必须遵循 `docs/governance/frontend-conventions.md`；该文件是前端编码约定的唯一事实来源。
- **需求文档规范**：每期细节需求文档必须遵循 `docs/governance/requirement-conventions.md`；该文件是需求文档写作的唯一事实来源。

项目当前为知识库前后端项目，技术栈与细节待确认；确认后先补充 `docs/governance/constitution.md` 与 `openspec/config.yaml` 的 context，再开始实现。
