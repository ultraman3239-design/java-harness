---
name: db-change
description: 任何表结构或字段变更时使用，强制 Flyway 增量迁移与文档同步。用户说"加字段 / 改表 / 加索引 / 迁移"时触发。
---

# 数据库变更流程

1. **只新增迁移**：`src/main/resources/db/migration/V<n>__desc.sql`，禁止修改已提交的 V1、V2……
2. **PG 语法**：索引用 `CREATE INDEX CONCURRENTLY`；注意大表回填要分批。
3. **更新实体**：保持 `ddl-auto: validate` 能校验通过，不允许 `update`。
4. **重新生成文档**：`make schema:gen` 更新 `docs/generated/db-schema.md`。
5. **深度验证**：`make verify:all`，用 Testcontainers 跑真实 PostgreSQL 验证迁移。

**禁止**：手改 `docs/generated/`；改历史迁移；用 `ddl-auto: update` 让 Hibernate 偷偷改表。
