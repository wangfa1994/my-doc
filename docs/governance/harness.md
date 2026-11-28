# Harness 适配说明

> Harness 指 AI 编码助手的运行环境（IDE / CLI）。本项目让所有 Harness 共享同一套治理规则与 skills。

## 单一来源与链接结构

```
.agents/skills/                 ← 唯一权威来源（21 个 skills）
├── openspec-*                  ← OpenSpec CLI 生成（6）
├── brainstorming/ … writing-skills/   ← Superpowers 官方 core skills（15）
└── .openspec-target            ← OpenSpec 工具目标标记

.codebuddy/skills/ → 符号链接 → .agents/skills/   （CodeBuddy）
.claude/skills/    → 符号链接 → .agents/skills/   （Claude Code）
```

各 Harness 目录中的 skills 条目均为符号链接，指向 `.agents/skills/`。**不要直接编辑链接副本**；修改请改来源目录。

| Harness | 读取路径 | 调用形式 | 状态 |
| --- | --- | --- | --- |
| CodeBuddy | `.codebuddy/skills/` + `AGENTS.md` | `/openspec-propose`、`/brainstorming` 等 | 已配置 |
| Claude Code | `.claude/skills/` + `AGENTS.md`（或 `CLAUDE.md`） | `/openspec-propose` | 已配置 |
| Codex | `.agents/skills/`（共享） | `$openspec-propose` | 已配置 |
| Cursor | `.agents/skills/`（共享） | `/openspec-propose` | 已配置 |
| 其他读取 `AGENTS.md` 的工具 | `AGENTS.md` | 依工具而定 | 由入口文件覆盖 |

## 初始化时已完成

1. `openspec init --scope project --tools codebuddy,agents,claude,codex,cursor --language zh`
   - 生成 `openspec/`（config.yaml / specs / changes/archive）
   - 生成 6 个 OpenSpec skills 到 `.agents/skills/` 并链接到各 Harness
2. 从 `obra/superpowers` 官方仓库拉取 15 个 core skills 到 `.agents/skills/`
3. 为 CodeBuddy / Claude 建立 Superpowers skills 符号链接
4. 创建 `AGENTS.md` 作为统一入口，`docs/governance/` 作为治理文档

## 维护

- **更新 OpenSpec skills**：`openspec update`（使用 `--scope project` 初始化的项目需在仓库内执行）。
- **更新 Superpowers skills**：从官方仓库重新拉取 `skills/` 覆盖 `.agents/skills/` 下对应目录；不要改链接。
- **新增 Harness**：在 `.agents/skills/.openspec-target` 追加目标 ID 后运行 `openspec init --scope project --tools <id>`；对 `own-files` 类工具（如 Claude / CodeBuddy）还需建立符号链接。
- **校验链接完整性**：`find .codebuddy/skills .claude/skills -type l -exec test ! -e {} \; -print`（无输出即正常）。
- **切换 IDE 后**：重启工具以刷新 skills 列表。

## 注意事项

- `using-superpowers` skill 要求"每次响应前先检查相关 skill"；该规则也已写入 `AGENTS.md`，即使工具不加载 skills 也应遵守。
- Superpowers 的部分 skill 引用 `references/<harness>-tools.md` 适配特定工具；这些 reference 文件已随 skills 一同纳入。
