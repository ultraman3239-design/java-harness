---
name: verify
description: 改完 Java 代码后运行分层验证闭环。用户说"验证 / 检查 / 跑测试 / 提交前检查"时触发。
---

# 验证闭环

1. 运行 `make verify`（fast）：格式检查 → 编译 → 单元/架构/契约守卫测试。目标 90 秒内出结果。
2. 失败时读 `.report/verify.json` 定位是哪一层，再看 `.report/<层名>.log`，不要靠猜。
3. L0 格式失败 → `mvn spotless:apply`；L1 失败 → 读 `target/surefire-reports/` 的报错行。
4. 只有 fast 全绿才提交。改了迁移或契约时，再跑 `make verify:all`（真实 PG + 契约漂移检查）。

**禁止**：跳过 verify 直接提交；把失败测试改成 `@Disabled`；只跑部分测试就宣称完成。
