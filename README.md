# my-doc

知识库前后端项目。技术栈已锁定（见 [`openspec/specs/tech-stack/spec.md`](openspec/specs/tech-stack/spec.md)），前后端脚手架已初始化，业务代码按规范逐步加入。

## 治理结构

```
my-doc/
├── AGENTS.md                 # AI agent 统一入口与强制工作流（所有 Harness 必读）
├── openspec/                 # 规范与变更的单一事实来源
│   ├── config.yaml           # 项目配置（schema: spec-driven，中文）
│   ├── specs/                # 当前系统规范（tech-stack）
│   └── changes/archive/      # 已归档变更
├── .agents/skills/           # 唯一 skills 来源（21 个）
│   ├── openspec-*            # OpenSpec 工作流（6）
│   └── <superpowers skills>/ # Superpowers 方法论（15）
├── .codebuddy/skills/        # CodeBuddy 入口（符号链接）
├── .claude/skills/           # Claude Code 入口（符号链接）
├── docs/governance/          # 治理文档
│   ├── constitution.md       # 项目宪法（含已锁定技术基线）
│   ├── workflow.md           # 工作流指南
│   └── harness.md            # Harness 适配说明
├── my-doc-backend/           # 后端：Java 21 + Maven + Spring Boot 3.5.16
├── my-doc-frontend/          # 前端：Vue 3.5 + TypeScript + Vite
├── apps/                     # 早期占位目录（保留作未来扩展）
└── packages/                 # 共享代码（可选）
```

## 技术栈

| 层 | 技术 |
| --- | --- |
| 后端 | Java 21 · Maven · Spring Boot 3.5.16 · PostgreSQL 18.7 · springdoc-openapi 2.8.x · Spring Security + JWT |
| 前端 | Vue 3.5 · TypeScript · Arco Design Vue · Pinia · Vue Router · TailwindCSS 4 · Tiptap 3 |
| 数据库 | 本地 PostgreSQL 18.7，数据库 `my-doc`，用户 `postgres` |

后端为模块化单体，按 `gateway` / `auth` / `business` / `ai` 组织包结构，未来演进为独立服务。

## 快速开始

### 数据库

本地 PostgreSQL 需在运行，数据库 `my-doc` 已初始化：

```bash
/Library/PostgreSQL/18/bin/psql -h localhost -U postgres -d "my-doc" -c "SELECT 1;"
```

### 后端

数据库密码通过环境变量注入（不写死在配置中）：

```bash
cd my-doc-backend
export DB_PASSWORD=<本地 PostgreSQL 密码>
mvn spring-boot:run
# Swagger UI: http://localhost:8080/swagger-ui.html
# 健康检查: http://localhost:8080/
```

也可用 `DB_URL` / `DB_USERNAME` 覆盖数据源配置。生产环境用 `JWT_SECRET` 覆盖默认密钥。

### 前端

```bash
cd my-doc-frontend
npm install
npm run dev
# http://localhost:5173（/api 代理到后端 8080）
```

### AI 协作流程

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

- Node.js ≥ 22.20.0（当前 v24.22.0），npm 11.19.1
- Java 21（当前 GraalVM 21.0.7），Maven 3.9.2
- PostgreSQL 18.7（`/Library/PostgreSQL/18/bin/psql`）
- OpenSpec CLI（`openspec --version` → 2.1.1）

## 待办

- [ ] 建立 CI（测试 + `openspec validate --all`）
- [ ] 用 Flyway 建立首个带 `COMMENT` 的 migration
- [ ] 实现认证模块（登录 / JWT 签发）
- [ ] 生成 OpenAPI 类型到前端
