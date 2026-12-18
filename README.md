# Java 微服务 Harness Engineering 骨架

面向 **Java 21 / Spring Boot 3** 微服务的最小可用 Harness：把"代理和人都需要知道的东西"写进仓库，让改完代码能自己验证、契约能自动同步、规则能被机器强制执行。

> 核心公式：**Agent = Model + Harness**。模型不是瓶颈，环境才是。这套骨架就是环境。

---

## 一、设计思路

微服务把服务发现、配置、MQ、数据库都推到云端；AI 代理写完代码却无法本地验证，只能"推预发 → 人工验证 → 截图贴回"，半小时改一个参数。Harness Engineering 就是把这条断裂的循环重新闭合。

| 原则 | 反面 | 落地机制 |
|---|---|---|
| 隐性知识显式化 | 规则在老员工脑子里 | `AGENTS.md` 地图 + `docs/ARCHITECTURE.md` |
| 反馈机器可读 | 截图问"哪儿错了" | `.report/verify.json` + 分层日志 |
| 契约是唯一真相源 | 文档说有、代码没有 | `docs/api/openapi.yaml` 生成 + CI 漂移门禁 |
| 规则可强制执行 | 靠自觉 | hooks + ArchUnit + Flyway + CI |

### 五层结构

| 层 | 解决的问题 | 落地机制 | 对应文件 |
|---|---|---|---|
| 1 环境 | 依赖在云端，本地起不来 | H2 内存库跑测试、compose 起真实依赖 | `application.yaml`、`deploy/dev-compose.yaml` |
| 2 上下文 | 代理看不懂仓库 | 地图式 AGENTS.md + 自动生成文档 | `AGENTS.md`、`docs/generated/` |
| 3 工具 | 常用操作没有统一入口 | 一条命令完成生成/验证/造数 | `Makefile`、`scripts/*.sh` |
| 4 验证 | 改完不知道对不对 | 分层验证 + 结构化报告 | `scripts/verify.sh`、各测试类 |
| 5 约束 | 规则靠口头传达 | pre/post hooks + 架构守卫 + CI | `.claude/hooks/`、`.github/workflows/ci.yaml` |

---

## 二、目录结构

```
java-harness/
├── AGENTS.md                  # 精简地图（45 行）
├── Makefile                   # 统一命令入口
├── pom.xml                    # Java 21 + Spring Boot 3.3.5
├── .claude/
│   ├── settings.json          # hooks 注册
│   ├── hooks/{guard,format}.py
│   └── skills/{verify,api-contract,db-change}/SKILL.md
├── scripts/
│   ├── verify.sh              # 分层门禁 + JSON 报告
│   ├── gen-api.sh             # 导出 OpenAPI
│   ├── gen-db-schema.sh       # 导出表结构
│   ├── check-contract.sh      # 契约漂移检查
│   └── seed.sh                # 造数
├── docs/
│   ├── ARCHITECTURE.md
│   ├── api/openapi.yaml       # 前后端唯一契约（生成物）
│   ├── generated/db-schema.md # 表结构（生成物）
│   └── exec-plans/active.md   # 计划 + 黄金原则
├── frontend/                  # Orval + Prism 协作层
└── src/
    ├── main/java/.../order/   # controller/service/repository/domain/api.dto
    └── test/java/.../
        ├── order/             # 单元测试 + API 契约守卫
        ├── architecture/      # ArchUnit 分层守卫
        └── contract/          # 生成器 + 真实 PG 集成测试
```

---

## 三、快速开始

环境：JDK 21、Maven 3.9+；深度验证另需 Docker。

**当前 Windows 环境没有 `make`**，直接跑脚本即可，与 Makefile 目标一一对应：

```bash
cd java-harness
mvn -q test                  # 快速测试：3 架构 + 4 API + 3 业务 = 10 项全绿
./scripts/gen-api.sh         # 生成 docs/api/openapi.yaml
./scripts/gen-db-schema.sh   # 生成 docs/generated/db-schema.md
./scripts/verify.sh fast     # 默认门禁，输出 .report/verify.json
./scripts/verify.sh all      # 深度门禁（需 Docker）
```

有 `make` 时等价命令为 `make verify` / `make api:gen` / `make verify-all`。本地起真实依赖用 `make dev`（PostgreSQL + Redis）。

---

## 四、日常使用（四种场景）

### 1. 改业务逻辑 —— 快速高质量迭代

```
改代码 → hook 自动 spotless:apply → ./scripts/verify.sh fast → 读报告 → 提交
```

fast 层冷启动约 1～2 分钟，Maven 缓存后显著加快。失败先看 `.report/verify.json` 定位层，再看对应日志：

| 层 | 检查内容 | 失败后看 |
|---|---|---|
| L0 | 格式 + 编译 | `.report/L0_format.log`、`.report/L0_compile.log` |
| L1 | 单元 3 项 + 架构 3 项 + 契约守卫 4 项 | `target/surefire-reports/` |
| L2 | 真实 PG 集成（可选） | `.report/L2_integration.log` |
| L3 | 契约漂移（可选） | `.report/contract-diff.txt` |

只有 fast 全绿才提交；**禁止**把失败测试改成 `@Disabled` 绕过。

### 2. 加/改 API —— 前后端协作

```
1. 实现 Controller / DTO（record + validation + @Schema）  # 真相源是代码注解
2. ./scripts/gen-api.sh               # 从应用导出契约（契约是生成物，勿手改）
   npm -C frontend run api:gen        # 生成 TS 类型与 client
   npm -C frontend run mock           # 起 mock，前端并行开发
3. ./scripts/check-contract.sh        # 确认无漂移
   ./scripts/check-breaking.sh        # 确认无破坏性变更（删路径/删字段/改类型）
```

前端在后端实现完成前就能用 mock 开发；CI 拦截契约漂移与破坏性变更。契约方向是 **code-first**：代码注解是唯一编辑源，yaml 与 TS client 都是生成物。

### 3. 改表结构

只新增 `V2__xxx.sql` 到 `src/main/resources/db/migration/`（**不改历史迁移**）→ 改实体保持 `ddl-auto: validate` 通过 → `./scripts/gen-db-schema.sh` → `./scripts/verify.sh all` 用真实 PostgreSQL 验证。

### 4. 发版前

`./scripts/verify.sh all`，确认 L0–L3 全绿；CI 自动复跑并上传报告。

---

## 五、精简的 AGENTS.md / hooks / skills 怎么设计

**克制是核心**：三者加起来不到 150 行，因为越长越没人读、越容易过期。

| 组件 | 行数 | 设计取舍 |
|---|---|---|
| `AGENTS.md` | 45 | 只给"去哪找什么"的索引和硬规则，不复制文档全文 |
| `guard.py` | 23 | 只拦 6 类危险命令，其余放行，不替人做决策 |
| `format.py` | 21 | 只做一件事：编辑 Java 后自动 `spotless:apply` |
| `verify` skill | 10 | 固定四步 + 两条禁令，不解释原理 |
| `api-contract` skill | 12 | 把"code-first 生成契约"固化成 5 步 |
| `db-change` skill | 12 | 把 Flyway 纪律固化成 5 步 |

hooks 注册在 `PreToolUse`（Bash）和 `PostToolUse`（Edit/Write）：把必须做的自动化，把不能做的拦下来。

---

## 六、快速前后端协作为什么成立

**单一真相源 + 双向自动生成**：

```
后端代码 ──springdoc──> docs/api/openapi.yaml ──Orval──> TS 类型 / fetch client
                              │
                              └──Prism──> mock server（后端未就绪也能联调）
```

- 后端不手写契约文档，契约从运行中的应用导出 → 不会过期。
- 前端不手写 API 类型，从契约生成 → 不会和后端漂移。
- CI 重新生成契约并 diff → 改了接口却没更新契约，直接失败。

---

## 七、快速高质量迭代为什么成立

| 检查 | 耗时 | 触发时机 |
|---|---|---|
| L0 格式 + 编译 | 秒级 | 每次保存（hook）/ verify |
| L1 单元测试 3 项 | <1 秒 | 每次改代码 |
| L1 架构守卫 3 项 | 秒级 | 每次改代码 |
| L1 契约/API 守卫 4 项 | 15 秒 | 每次改代码 |
| L2 真实 PostgreSQL | 分钟级 | 发版前 / verify:all |
| L3 契约漂移 diff | 秒级 | CI / verify:all |

失败以机器可读形式落盘，不需要靠猜——这是代理能连续迭代多轮而不卡住的原因。

---

## 八、迁移到你的真实项目

1. 拷贝 `.claude/`、`scripts/`、`Makefile` 到目标仓库根目录。
2. 按真实结构调整 `AGENTS.md` 的"去哪找什么"表格和硬规则。
3. 把示例测试换成现有测试，保留架构守卫与契约守卫思路。
4. 用 `DbSchemaGenerator` 的模式导出真实 schema（多 schema 时按 schema 分组）。
5. CI 先接 `verify.sh fast` + `check-contract.sh`，快门禁禁止入主干。
6. 每周花 20 分钟更新 `docs/exec-plans/active.md` 的黄金原则，防止代理复制坏模式。

## 九、度量指标

| 指标 | 含义 | 目标 |
|---|---|---|
| 自闭环率 | 代理无需人工介入即可修好的比例 | >80% |
| L0/L1 反馈延迟 | 改一行到拿到结果 | <30 秒 |
| 契约漂移次数 | CI 检出不一致的次数 | 0 |
| 人工接管次数 | 每百次提交的接管数 | 持续下降 |

---

**一句话总结**：把"让不可靠组件可靠运行"这套后端手艺，从服务本身搬到仓库和工具链上——**模型是 CPU，Harness 是操作系统**。
