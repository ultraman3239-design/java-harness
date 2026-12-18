# 订单服务 · Agent 工作手册

> 这是地图，不是百科全书。按需跳转，不要一次读完。

## 去哪找什么

| 我想知道 | 去哪 |
|---|---|
| 模块边界与依赖方向 | `docs/ARCHITECTURE.md` |
| API 契约（前后端唯一真相源） | `docs/api/openapi.yaml` |
| 表结构（自动生成，勿手改） | `docs/generated/db-schema.md` |
| 当前改动计划与技术债 | `docs/exec-plans/active.md` |
| 全部可执行命令 | `Makefile` |
| 验证流程 | `.claude/skills/verify/SKILL.md` |

## 硬规则

1. **API 变更（code-first）**：改 Controller/DTO（record + validation + @Schema）→ `make api:gen` 从代码导出 yaml → 提交 yaml → 前端 `npm -C frontend run api:gen`。契约由代码生成，禁止手改。
2. **表结构变更**：只新增 Flyway 迁移到 `src/main/resources/db/migration/`，禁止改历史迁移；改完 `make schema:gen`。
3. **分层**：业务逻辑只在 `..service..`；Controller 只做校验与响应；`domain` 不依赖 controller/service/repository。
4. 禁止手改 `docs/generated/` 与 `docs/api/openapi.yaml`（只能由 gen 脚本产出）。
5. 提交前 `make verify` 必须全绿；禁止 force push、DROP TABLE、删 `.git`。
6. 配置统一走 `@ConfigurationProperties`，禁止散落 `@Value` 魔法字符串。

## 常用命令

```bash
make dev          # 起 PostgreSQL + Redis（Docker）
make test         # 快速测试（H2，无需 Docker）
make verify       # 默认门禁：格式 → 编译 → 单元/架构/契约守卫
make verify:all   # 加真实 PG（Testcontainers）+ 契约漂移检查
make api:gen      # 从应用导出 OpenAPI 到 docs/api/openapi.yaml
make schema:gen   # 导出表结构到 docs/generated/db-schema.md
```

无 `make` 时直接跑 `scripts/*.sh`，效果相同。

## 迭代闭环

改代码 → `make verify`（秒级反馈）→ 全绿再提交。失败先读 `.report/verify.json` 和对应 `.log`，不要靠猜。

## 前后端协作

`docs/api/openapi.yaml` 是唯一真相源，由后端代码经 springdoc 生成（code-first，禁止手改）。后端改 Controller/DTO → `make api:gen` 重新导出并提交 yaml；前端 `npm -C frontend run api:gen` 生成 TS 类型与 client，`npm run mock` 起 mock 服务并行开发。CI 重新生成并 diff，漂移即失败，另用 openapi-diff 拦截破坏性变更。

## Skill 路由

- 改完代码要验证 → `verify`
- 新增/修改 API → `api-contract`
- 改表结构 → `db-change`
