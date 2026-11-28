# 后端编码约定

> 本文件是后端代码组织与 API 响应约定的**唯一事实来源**。
> `AGENTS.md`、`openspec/config.yaml` 与项目宪法只引用本文件，不复制具体规则。
> 后端编码、设计、任务与审查均须遵循本文件；变更本文件必须通过 OpenSpec 变更流程。

## 1. 适用范围

适用于 `my-doc-backend/src/main/java/com/mydoc/` 下的全部生产代码，以及后续新增的后端模块与业务功能。

## 2. 模块优先的目录结构

后端采用**模块优先**而非全局层级优先。`gateway` / `auth` / `business` / `ai` 是一级模块；每个模块内部统一包含六类子包：

```text
com.mydoc/
├── gateway/
│   ├── controller/   请求入口，返回 Result
│   ├── service/      业务用例与事务边界
│   ├── dto/          本模块请求/响应/跨模块契约 DTO
│   ├── dao/          本模块持久化访问
│   ├── entity/       本模块持久化模型
│   └── config/       网关专属配置（如 SecurityConfig）
├── auth/             controller/service/dto/dao/entity/config
├── business/         controller/service/dto/dao/entity/config
├── ai/               controller/service/dto/dao/entity/config
├── config/           跨模块全局 Spring 配置（与 auth/ai 同层）
└── common/
    ├── util/         无状态通用工具
    └── result/       统一响应封装与全局异常处理
```

每个子包必须有 `package-info.java`，说明该层职责、config 归属与 DTO 边界。禁止用空的无说明目录表达结构。

## 3. 五层职责

- `controller`：接收并校验 HTTP 请求，调用本模块 `service`，返回 `Result<T>`；不承载业务规则，不直接访问 `dao` / `entity`。
- `service`：实现业务用例、编排流程与事务边界；向上返回 DTO；跨模块只暴露本模块接口。
- `dto`：承载请求 DTO、响应 DTO 与跨模块契约 DTO；归提供方模块所有。
- `dao`：封装本模块持久化查询与仓储实现；不向其他模块暴露。
- `entity`：定义本模块持久化模型；不跨模块暴露。

五层是模块**内部**组织方式，不改变 `doc-gateway` / `doc-auth` / `doc-business` / `doc-ai` 的服务边界。

## 4. 配置类归属

所有 Spring 配置类（如 `@Configuration`、`@ConfigurationProperties`）**必须**放在 `config` 包中：

- 只被单一模块使用的配置 → `<module>/config`。
- 跨模块共享或影响整个应用的配置 → `com.mydoc.config`，与 `auth` / `ai` 等模块同层。
- `common` **禁止**存放配置类；`controller` / `service` / `dto` / `dao` / `entity` 中也禁止散落配置类。

现有 `SecurityConfig` 属于网关职责，固定放在 `gateway/config`。

## 5. DTO 规则

- 每个模块拥有自己的 `dto` 子包；DTO 归提供方模块所有。
- 模块 A 通过接口向模块 B 暴露数据时，传递模块 A `dto` 包中的 DTO，不传递模块 A 的 `entity`。
- `common` 中禁止建立共享 DTO 包，禁止把多个模块都要用的 DTO 提到公共池。
- `controller` 接收请求 DTO，`service` 返回响应 DTO，由 `controller` 统一包装为 `Result<T>`。
- 模块之间仍仅通过接口或契约交互；禁止跨模块的 `dao` 与 `entity` 直接依赖。

## 6. 工具与响应封装归属

- `common/util` 只放无业务语义、无状态、跨模块通用的工具函数（字符串、时间、加解密辅助等）。
- 业务专属逻辑归各模块 `service`，不得塞进 `common/util`。
- `common/util` 禁止存放 DTO、业务响应类型、entity 或配置类。
- `common/result` 存放 `Result<T>` 与 `GlobalExceptionHandler`，不放 DTO。

## 7. 统一响应格式

所有业务 API **必须**以 `Result<T>` 返回，结构固定为 `code` / `message` / `data`：

- `code`：`int`，`0` 表示成功，非 `0` 表示业务错误。该语义长期稳定，后续变更不得更改。
- `message`：成功时为 `success`；失败时为错误描述。
- `data`：业务数据；失败时为 `null` 或空。

`Result<T>` 放在 `common/result`，提供成功与失败的静态构造方法。业务错误由 `GlobalExceptionHandler`（`@RestControllerAdvice`）统一包装，禁止各 controller 各自 try-catch 拼接响应结构。

框架管理的端点（`/actuator/**`、`/v3/api-docs`、`/swagger-ui/**`）不受本规范包装，保持 Spring / Springdoc 默认格式。

`HealthController` 属于业务代码，位于 `gateway/controller`，返回 `Result<Map<String,String>>`，其 `data` 保留 `service` 与 `status` 字段。

## 8. 后端编码检查清单

提交后端变更前后逐项检查：

- [ ] 新增模块已建立 `controller` / `service` / `dto` / `dao` / `entity` / `config` 六个子包，且各有 `package-info.java`。
- [ ] 类文件位于职责匹配的层级；`controller` 未承载业务规则，未直接访问 `dao` / `entity`。
- [ ] 配置类位于 `config` 包；模块专属配置在模块内，全局配置在 `com.mydoc.config`，`common` 中无配置类。
- [ ] DTO 位于提供方模块的 `dto` 包；跨模块接口未传递 entity，`common` 中无共享 DTO。
- [ ] 跨模块工具在 `common/util`；业务专属逻辑未误放工具包；`common/util` 中无 DTO 与业务响应类型。
- [ ] 业务 API 返回 `Result<T>`，`code=0` 为成功、非 0 为失败，失败 `data` 为 `null` 或空。
- [ ] 异常处理由 `GlobalExceptionHandler` 统一完成，controller 未自行拼接响应结构。
- [ ] 框架端点（actuator / OpenAPI / Swagger）保持默认格式，未被 `Result` 包装。
- [ ] 新增或修改的行为有测试覆盖，测试先于实现编写并通过。
