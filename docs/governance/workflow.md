# 开发工作流指南

> 本指南把 SDD、OpenSpec、Superpowers 串成一套可执行流程。
> agent 的强制行为规则见根目录 `AGENTS.md`；本文件面向人类伙伴说明完整流程与命令。

## 流程总览

```
① brainstorm/explore  →  ② propose  →  ③ apply(TDD)  →  ④ review  →  ⑤ verify  →  ⑥ archive
      想清楚               写规范          写代码          查问题        取证         更新 specs
```

## ① 探索与澄清

- 需求模糊时：`/openspec-explore`（读代码、权衡方案、给出建议，不写代码），或 `brainstorming` skill。
- 输出：对"做什么、为什么、边界在哪"的一致理解。小改动在对话中确认；大改动形成书面设计。

## ② 提案（规划工件，不写代码）

```text
/openspec-propose <变更名>
```

### 变更命名约定

变更名格式为 `NNN-功能名`，其中 `NNN` 是三位全局递增编号（从 `001` 起），功能名用 kebab-case 英文短描述。

```text
openspec/changes/001-add-kb-search/
openspec/changes/002-add-folder-tree/
```

规则：

- **编号三位、全局递增**：位数固定保证字典序 = 数字序；编号只增不复用，即使变更放弃也保留空缺。
- **功能名 kebab-case 英文**：小写字母、数字、连字符；不要用下划线（CLI 拒绝），避免中文（shell / Git / URL 场景易出问题）。
- **不要自己写日期**：`openspec archive` 会自动在归档目录名前加当天日期 `YYYY-MM-DD-`，且无选项关闭。手写日期会导致归档后日期重复（如 `2026-11-28-2026-11-28-001-xxx`）。

归档后自然形成"日期 + 序号 + 功能"三段式，按字典序排列即为严格的时间顺序：

```text
openspec/changes/archive/2026-11-28-001-add-kb-search/
openspec/changes/archive/2026-11-29-002-add-folder-tree/
```

生成 `openspec/changes/<name>/`：

| 文件 | 内容 |
| --- | --- |
| `proposal.md` | 为什么做、改什么、不改什么 |
| `design.md` | 技术方案与权衡 |
| `specs/<capability>/spec.md` | 需求与场景（增量 delta），使用 SHALL/MUST |
| `tasks.md` | 实现清单（按依赖排序） |

- 检查工件：`openspec status --change <name>`、`openspec validate <name>`。
- **边界**：此阶段授权规划，不授权实现。用户确认后再进入下一阶段。

## ③ 实现（用户明确说"开始"后）

```text
/openspec-apply-change
```

- 逐项执行 `tasks.md`，每完成一项更新勾选状态。
- 强制 TDD：失败测试 → 最小实现 → 通过 → 提交。
- 复杂任务：`subagent-driven-development`（每任务派发 subagent + 两阶段审查）或 `executing-plans`；可并行时用 `dispatching-parallel-agents`。
- 需要隔离工作区：`using-git-worktrees`。
- 需要调整计划：`/openspec-update-change`，不要直接改实现绕过规范。

## ④ 代码审查

- `requesting-code-review`：按严重程度报告问题；Critical 阻断继续。
- `receiving-code-review`：逐条响应反馈，必要时回到步骤 ③。

## ⑤ 验证

- `verification-before-completion`：运行测试与检查，给出证据。
- 未取得证据前不得声称完成。

## ⑥ 收尾与归档

- `finishing-a-development-branch`：验证测试，给出 merge / PR / keep / discard 选项并清理 worktree。
- `/openspec-archive-change <name>`：把变更移入 `openspec/changes/archive/`，并把 spec 增量合入 `openspec/specs/`。
- 归档后运行 `openspec validate --all` 确认主规范一致。

## 命令速查

| 动作 | 命令 / skill |
| --- | --- |
| 探索想法 | `openspec-explore` / `brainstorming` |
| 定位 Bug | `systematic-debugging` |
| 创建变更 | `openspec-propose <name>` |
| 查看状态 | `openspec status --change <name>` |
| 校验工件 | `openspec validate <name>` / `openspec validate --all` |
| 查看上下文 | `openspec context` |
| 实现变更 | `openspec-apply-change` |
| 归档变更 | `openspec-archive-change` |
| 更新 skills | `openspec update` |
| 诊断会话 | `diagnosing-superpowers` |

## 语言约定

工件正文用中文；OpenSpec 的结构标题（如 `## ADDED Requirements`）与 `SHALL` / `MUST` 关键字保留英文。该规则已写入 `openspec/config.yaml`。
