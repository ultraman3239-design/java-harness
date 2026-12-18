---
name: api-contract
description: 新增或修改后端 API 时使用，code-first 生成契约，保证前后端不同步。用户说"加接口 / 改接口 / 前后端联调"时触发。
---

# API 变更流程（code-first）

契约是**生成物，不是编辑源**。真相源是运行中的 Controller/DTO 注解。

1. **实现**：改 Controller + DTO，用 Java `record` + `jakarta.validation` + `@Schema` 注解。
2. **生成契约**：`make api:gen` 从应用导出 yaml 覆盖 `docs/api/openapi.yaml`，检查 diff 符合预期。
3. **前端同步**：`npm -C frontend run api:gen` 生成 TS 类型与 fetch client；`npm -C frontend run mock` 可脱离后端联调。
4. **破坏性检查**：`make api:check` 确认没有删路径/删字段/改类型等破坏性变更。
5. **验证**：`make verify`，契约守卫测试必须过。

**禁止**：手改 `docs/api/openapi.yaml`（会被 gen 覆盖）；前端手写 API 类型；改接口却不重新生成契约。
