# Design

## Context

后端脚手架目前只有模块级空包（`common` / `gateway` / `auth` / `business` / `ai`），`gateway` 下仅有一个 `HealthController` 与一个 `SecurityConfig`。技术栈规范已锁定模块化单体与服务边界，要求模块间仅通过接口交互、可提取为独立服务。本变更在**不触碰模块边界**的前提下，约定模块内部的组织方式。

## Goals / Non-Goals

**Goals:**
- 每个模块内部形成清晰的分层：controller 接请求、service 承业务、dto 承载传输、dao 管持久化、entity 作数据模型。
- 配置类统一放 `config` 包：模块专属放模块内 config，跨模块全局放与 auth/ai 同层的 `com.mydoc.config`。
- 通用工具有唯一归属（common/util），避免散落与重复；响应格式统一为 `Result`（code/message/data）。
- 跨模块只通过接口传递提供方模块的 DTO，不共享 entity，保持未来可拆分为 `doc-auth` / `doc-business` / `doc-ai` / `doc-gateway` 的能力。
- 把上述约定写成后端规范并对接治理层，使后续所有变更的编码强制对齐。

**Non-Goals:**
- 不改变模块边界、服务拆分路径与 API 契约。
- 不实现任何业务功能（本次只调结构、搬现有类）。
- 不引入新的框架或依赖。

## Decisions

### 决策一：模块优先，五层放模块内

采用"模块优先"而非"层级优先"：保留 `gateway/auth/business/ai/config/common` 一级包，每个业务模块内部再分五层（controller / service / dto / dao / entity）外加一个 `config` 子包。`dto` 置于 service 与 dao 之间，承担模块对外的数据传输与跨模块契约。

```
com.mydoc/
├── gateway/
│   ├── controller/    HealthController（从 gateway 根包移入）
│   ├── service/
│   ├── dto/
│   ├── dao/
│   ├── entity/
│   └── config/        ← SecurityConfig 移入此处
├── auth/
│   ├── controller/    service/    dto/    dao/    entity/
│   └── config/        ← 模块级配置
├── business/
│   └── controller/  service/  dto/  dao/  entity/  config/
├── ai/
│   └── controller/  service/  dto/  dao/  entity/  config/
├── config/            ← 全局配置（与 auth/ai 同层，跨模块共享的配置类）
├── common/
│   ├── util/          ← 跨模块通用工具
│   └── result/        ← 统一响应封装与全局异常处理（不放 DTO）
```

注意：`config` 在两处出现——业务模块**内部**的 `config` 放该模块专属配置；`com.mydoc.config` 放跨模块全局配置。`common` 只放工具与响应封装，不放配置。

**为什么不用层级优先**（controller/service/dao/entity 作全局顶层包）：那样会让 entity 与 dao 变成全局共享，所有模块引用同一批实体与仓储，模块间产生隐式耦合。将来拆 doc-auth 时需把实体从公共池摘出，拆分基本返工——与已归档的 `tech-stack` 规范中"模块间仅通过接口或契约交互"、"保持可提取为独立服务"直接冲突。

每个子包用 `package-info.java` 标注职责，使边界对人和 AI agent 都显式可见。

### 决策二：dto 放模块内，不放 common

每个模块有自己的 `dto` 子包，承载三类对象：

- **请求 DTO**（入参）：controller 接收，与 entity 解耦，避免外部直接操纵持久化对象。
- **响应 DTO**（出参）：service 返回给 controller，经 `Result<T>` 包装。
- **跨模块契约 DTO**：模块 A 通过接口向模块 B 暴露数据时，传递 A 自己 `dto` 包中的 DTO，而不是 A 的 entity。

**为什么不放 common/dto**：跨模块共享 DTO 会让所有模块依赖同一个 DTO 池，重新引入耦合——与"跨模块用接口传 DTO、不共享 entity"的初衷相悖。DTO 归提供方模块所有，消费方依赖的是提供方的接口及其 DTO，而非全局池。

### 决策三：配置类统一放 config 包

所有 `@Configuration` / `@ConfigurationProperties` 等配置类 MUST 放在 `config` 包中，不得散落在业务包或其它层级。分两级：

- **模块内 config**：模块专属配置放该模块的 `config` 子包。`SecurityConfig` 移入 `gateway/config`——它属于网关职责（路由与安全），微服务阶段随 `doc-gateway` 演进。
- **全局 config**：跨模块共享的配置放 `com.mydoc.config`（与 `auth` / `ai` 同层），如全局 Jackson、异步线程池、跨域等。

**为什么不放 common**：`common` 定位为无状态工具与响应封装，配置类带 Spring 容器语义，职责不同，混放会稀释 common 的边界。

### 决策四：util 放 common 下

`common/util` 只放无业务语义的通用工具（字符串、时间、加解密辅助等）。业务专属逻辑归各自模块的 service，不得塞进 util。

### 决策五：统一响应格式 `Result<code, message, data>`

所有业务 API 的返回值统一封装为 `Result<T>`，三个字段：`code`（int）、`message`（String）、`data`（T）。

- `code = 0` 表示成功，非 0 为业务错误码；`message` 成功时为 `"success"`，失败时为错误描述；失败时 `data` 为 null 或空。
- 放在 `common/result`，与 `common/util` 分开：前者是响应数据结构与横切处理，后者是无状态工具函数。
- 用 `@RestControllerAdvice` 实现 `GlobalExceptionHandler`，统一捕获异常并包装为 `Result`，避免每个 controller 各自 try-catch 拼格式。
- 框架管理的端点（`/actuator/**`、`/v3/api-docs`、`/swagger-ui/**`）不由本规范包装，保持 Spring/Springdoc 默认格式。
- 现有 `HealthController` 是业务代码，改为返回 `Result<Map<...>>`；验证时其 `data` 内仍含 `service` 与 `status` 字段。

**为什么不用裸返回值或各模块自定义**：多模块各自拼响应会导致前端无法确定解析方式，且与已归档规范"API 契约单一来源"的精神冲突——统一结构是契约的一部分。

### 决策六：规范写入项目规则，单一来源

本变更确立的后端约定必须对后续所有变更的编码生效，因此写入项目治理层。采用"单一来源 + 引用"：

- **唯一事实来源**：`docs/governance/backend-conventions.md` 完整描述后端编码规范（五层结构、config 归属、DTO 规则、Result 响应、检查清单）。
- **AGENTS.md**：在"项目约定"中加一条强制引用，使所有 Harness 的 agent 每次会话都读到"后端编码须遵循 backend-conventions.md"。
- **`openspec/config.yaml` context**：加一行引用，使 agent 生成所有工件时都对齐后端规范。
- **宪法**：加一条原则性条款（只引用文档，不复制细节），保持宪法简洁。

**为什么不把细节直接写进 AGENTS.md / 宪法 / config**：多处复制同一规范会导致漂移——改一处忘其余。单一来源 + 引用保证规范一致且易维护。

## Risks / Trade-offs

- **[同名类分散在各模块]** → 每个模块都有 controller/service 等同名包，跨目录查找同类文件稍慢；Mitigation：IDE 按类名检索即可，且模块内聚带来的可拆分性收益更大。
- **[极少数真正跨模块的实体归属难定]** → 可能出现多个模块都要用的数据模型；Mitigation：通过模块间接口传递**提供方模块 dto 包中的 DTO**，不共享 entity；DTO 归提供方所有，消费方只依赖其接口与 DTO，不放 common/dto。
- **[空包不被 Git 跟踪]** → git 不跟踪空目录；Mitigation：每个新建子包都放 `package-info.java`，既标注职责又保证目录被提交。
- **[统一响应与既有客户端的兼容性]** → 当前无外部客户端与业务代码，仅 HealthController 受影响；Mitigation：本变更内同步改造 HealthController 并验证，无历史包袱。
- **[code 语义需长期稳定]** → 一旦前端按 code 判断业务状态，更改成功码会破坏兼容；Mitigation：0 = 成功、非 0 = 失败写入规范，后续变更不得更改该语义。
- **[全局 config 与模块 config 边界模糊]** → 配置类可能放错层级；Mitigation：规范明确——只被一个模块用的放模块内 config，被多个模块共用或影响整个应用的放 com.mydoc.config，Code Review 时检查。

## Migration Plan

1. 为 `auth` / `business` / `ai` 各建 `controller` / `service` / `dto` / `dao` / `entity` / `config` 六个子包及 `package-info.java`（config 为配置包，不属于 MVC 五层）。
2. 在 `gateway` 下建五层子包 + `config` 子包；新建全局 `com.mydoc.config` 包；在 `common` 下建 `util` 与 `result` 包，各配 `package-info.java`。
3. 实现 `Result<T>` 与 `GlobalExceptionHandler`。
4. 把 `HealthController` 移入 `gateway/controller` 并改为返回 `Result<Map<...>>`；把 `SecurityConfig` 移入 `gateway/config`。
5. 更新各级 `package-info.java` 描述，说明五层结构、配置包归属与响应约定。
6. 新建 `docs/governance/backend-conventions.md`，并在 `AGENTS.md`、`openspec/config.yaml`、`docs/governance/constitution.md` 中加引用。
7. 验证：`mvn clean compile` 通过；后端启动后 `/` 返回 code=0 的 Result 结构，`/actuator/health` 仍返回 Spring 默认格式；`openspec validate --all` 通过。

回滚：删除新增子包、把 `HealthController` 移回 `gateway` 根包并恢复裸返回值即可；无数据迁移。

## Open Questions

无。方案已由人类伙伴选定（模块优先 / 五层在模块内 / code=0 / DTO 放模块内 / 配置类放 config 包 / 规范写入项目治理层），其余细节可由本设计直接确定。
