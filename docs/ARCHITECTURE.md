# 架构地图

## 分层与依赖方向

```
controller  →  service  →  repository  →  domain
     ↓              ↓             ↓
   DTO/校验      业务规则       JPA 持久化     实体/枚举/异常
```

依赖只能向右，由 `ArchitectureTest`（ArchUnit）强制执行：

- controller 不得依赖 repository
- service 不得依赖 controller
- domain 不得依赖 controller / service / repository

## 模块职责

| 包 | 职责 | 允许依赖 |
|---|---|---|
| `..order.controller..` | HTTP 路由、参数校验、异常映射 | service、api.dto、domain |
| `..order.service..` | 事务边界、业务规则 | repository、domain、api.dto |
| `..order.repository..` | 数据访问 | domain |
| `..order.domain..` | 实体、枚举、业务异常 | 仅 Jakarta/JDK |
| `..order.api.dto..` | 请求/响应契约（Java record） | domain（仅出参转换） |

## 关键设计

- **DTO 用 `record`**：天然不可变，序列化行为稳定，springdoc 能直接生成 schema。
- **异常分层**：domain 抛业务异常，controller 的 `@RestControllerAdvice` 统一映射 HTTP 状态码。
- **Flyway 管表结构**：`ddl-auto: validate`，禁止 Hibernate 偷偷改表。
- **契约从代码生成**：`OpenApiSpecGenerator` 从运行中的应用导出 `docs/api/openapi.yaml`，CI 检查漂移。

## 数据流示例

`POST /api/v1/orders` → `OrderController.create` → `OrderService.create`（查重 + 事务）→ `OrderRepository.save` → `orders` 表 → `OrderResponse`。
