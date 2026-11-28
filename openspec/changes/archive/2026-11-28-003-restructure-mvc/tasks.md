# Tasks

## 1. 建立五层包结构

- [x] 1.1 为 `auth` 模块建 `controller` / `service` / `dto` / `dao` / `entity` / `config` 六个子包及各自 `package-info.java`，验证六个目录均被 Git 跟踪（含 package-info.java）。
- [x] 1.2 为 `business` 模块建六子包及 `package-info.java`，验证结构与 auth 一致。
- [x] 1.3 为 `ai` 模块建六子包及 `package-info.java`，验证结构与 auth 一致。
- [x] 1.4 在 `gateway` 下建六子包及 `package-info.java`；新建全局 `com.mydoc.config` 包及 `package-info.java`，验证config 位于与 auth/ai 同层。

## 2. 统一响应格式

- [x] 2.1 在 `common/result` 建包及 `package-info.java`，实现 `Result<T>` 泛型类（字段 code:int / message:String / data:T），提供成功与失败的静态构造，并验证 code=0 表示成功、非 0 表示失败。
- [x] 2.2 实现 `GlobalExceptionHandler`（`@RestControllerAdvice`），统一捕获异常包装为 `Result`（code 非 0、data 为 null），并验证框架端点（actuator/OpenAPI/Swagger）不受影响。
- [x] 2.3 在 `common/util` 建包及 `package-info.java`，验证其中不含 DTO 或业务响应类型。

## 3. 迁移现有类

- [x] 3.1 将 `HealthController` 从 `gateway` 根包移入 `gateway/controller`，并把返回值改为 `Result<Map<...>>`（data 内含 service 与 status 字段），验证包声明与 import 更新正确。
- [x] 3.2 将 `SecurityConfig` 从 `gateway` 根包移入 `gateway/config`，验证包声明更新且 Spring 仍能扫描到配置。
- [x] 3.3 更新各级 `package-info.java`，说明五层职责、config 包归属与 DTO 约定，并验证描述与 design.md 一致。

## 4. 规范固化（单一来源 + 治理层引用）

- [x] 4.1 新建 `docs/governance/backend-conventions.md`，完整写明五层结构、config 包归属、DTO 规则、Result 响应规范与编码检查清单，并验证文件覆盖 design.md 的全部后端决策。
- [x] 4.2 在 `AGENTS.md` 的"项目约定"加一条强制引用（后端编码须遵循 backend-conventions.md），并验证引用存在。
- [x] 4.3 在 `openspec/config.yaml` 的 context 加一行引用，并验证 `openspec context` 能解析该配置。
- [x] 4.4 在 `docs/governance/constitution.md` 加一条原则性条款（只引用文档、不复制细节），并验证宪法无规范细节重复。

## 5. 验证

- [x] 5.1 运行 `mvn clean compile`，验证退出码 0、无编译错误。
- [x] 5.2 启动后端并请求 `GET /`，验证返回 `{"code":0,"message":"success","data":{...}}` 结构。
- [x] 5.3 请求 `GET /actuator/health`，验证仍返回 Spring 默认格式 `{"status":"UP"}`（未被 Result 包装）。
- [x] 5.4 运行 `openspec validate --all`，验证全部通过。

## Workflow follow-up

- 本变更只调整代码组织与响应结构，不实现业务功能；DTO 的具体字段由后续业务变更定义。
- 归档后 `tech-stack` 规范合入"后端分层架构"与"统一响应格式"两条需求，成为后续变更的约束。
