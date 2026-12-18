package com.example.harness.contract;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

/** 显式执行：mvn test -Dtest=DbSchemaGenerator，从真实数据库导出表结构文档。 */
@SpringBootTest
@EnabledIfSystemProperty(named = "harness.gen", matches = "true")
class DbSchemaGenerator {

  @Autowired private JdbcTemplate jdbc;

  @Test
  void dumpSchema() throws Exception {
    List<Map<String, Object>> rows =
        jdbc.queryForList(
            """
            SELECT TABLE_NAME, COLUMN_NAME, DATA_TYPE, IS_NULLABLE
            FROM INFORMATION_SCHEMA.COLUMNS
            WHERE LOWER(TABLE_SCHEMA) = 'public'
              AND UPPER(TABLE_NAME) NOT LIKE 'FLYWAY%'
            ORDER BY TABLE_NAME, ORDINAL_POSITION
            """);

    StringBuilder md =
        new StringBuilder("# 数据库表结构\n\n")
            .append("> 自动生成，勿手改。来源：Flyway 迁移 + H2 PostgreSQL 模式。\n")
            .append("> 生产环境为 PostgreSQL，字段类型以 `db/migration/` 为准。\n\n");

    String current = "";
    for (Map<String, Object> row : rows) {
      String table = String.valueOf(row.get("TABLE_NAME"));
      if (!table.equals(current)) {
        current = table;
        md.append("## ").append(table).append("\n\n| 字段 | 类型 | 可空 |\n|---|---|---|\n");
      }
      md.append("| ")
          .append(row.get("COLUMN_NAME"))
          .append(" | ")
          .append(row.get("DATA_TYPE"))
          .append(" | ")
          .append(row.get("IS_NULLABLE"))
          .append(" |\n");
    }

    Path out = Path.of("docs/generated/db-schema.md");
    Files.createDirectories(out.getParent());
    Files.writeString(out, md, StandardCharsets.UTF_8);
    System.out.println("DB schema written to " + out.toAbsolutePath());
  }
}
