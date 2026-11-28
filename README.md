# my-doc

知识库前后端项目。技术栈与产品细节待确认；当前仓库已建立完整的 AI 协作治理骨架（SDD + Harness + OpenSpec + Superpowers），业务代码将在需求确认后按规范逐步加入。

## 治理结构

```
my-doc/
├── AGENTS.md                 # AI agent 统一入口与强制工作流（所有 Harness 必读）
├── openspec/                 # 规范与变更的单一事实来源
│   ├── config.yaml           # 项目配置（schema: spec-driven，中文）
│   ├── specs/                # 当前系统规范
│   └── changes/archive/      # 已归档变更
├── .agents/skills/           # 唯一 skills 来源（21 个）
│   ├── openspec-*            # OpenSpec 工作流（6）
│   └── <superpowers skills>/ # Superpowers 方法论（15）
├── .codebuddy/skills/        # CodeBuddy 入口（符号链接）
├── .claude/skills/           # Claude Code 入口（符号链接）
├── docs/governance/          # 治理文档
│   ├── constitution.md       # 项目宪法
│   ├── workflow.md           # 工作流指南
│   └── harness.md            # Harness 适配说明
├── apps/                     # 应用代码（待技术选型后填充）
│   ├── web/                  # 前端
│   └── api/                  # 后端
└── packages/                 # 共享代码（可选）
```

## 快速开始

1. 用你的 AI 工具打开本仓库（CodeBuddy / Claude / Codex / Cursor 均可），确认它读取了 `AGENTS.md`。
2. 有想法时说："用 `/openspec-explore` 探索 X" 或直接描述需求，agent 会先头脑风暴。
3. 确认方案后：`/openspec-propose <变更名>` 生成规范与任务。
4. 你确认后：`/openspec-apply-change` 实现（强制 TDD）。
5. 完成后：`/openspec-archive-change <变更名>` 归档并更新主规范。

完整流程见 [`docs/governance/workflow.md`](docs/governance/workflow.md)。

## 关键约定

- **规范先行**：任何行为变更都从 OpenSpec 变更开始，不直接写代码。
- **先对齐后构建**：新功能先头脑风暴，Bug 先系统性调试。
- **TDD**：实现阶段先写失败测试，再写最小实现。
- **证据优先**：声称完成前必须有测试/检查输出。
- **中文工件**：规范文档用中文，OpenSpec 结构标题与 SHALL/MUST 保留英文。

详细原则见 [`docs/governance/constitution.md`](docs/governance/constitution.md)。

## 环境要求

- Node.js ≥ 22.20.0（当前 v24.22.0）
- OpenSpec CLI（`openspec --version` → 2.1.1）

## 待办（需求确认后）

- [ ] 确定前后端技术栈与目录结构
- [ ] 补充项目宪法中的技术条款
- [ ] 补充 `openspec/config.yaml` 的 context
- [ ] 建立 CI（测试 + `openspec validate --all`）
