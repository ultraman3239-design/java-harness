# 数据库表结构

> 自动生成，勿手改。来源：Flyway 迁移 + H2 PostgreSQL 模式。
> 生产环境为 PostgreSQL，字段类型以 `db/migration/` 为准。

## orders

| 字段 | 类型 | 可空 |
|---|---|---|
| id | bigint | NO |
| order_no | character varying | NO |
| amount | numeric | NO |
| status | character varying | NO |
| created_at | timestamp | NO |
