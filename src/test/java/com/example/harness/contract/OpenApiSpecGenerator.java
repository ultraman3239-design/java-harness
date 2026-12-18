package com.example.harness.contract;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

/** 显式执行：mvn test -Dtest=OpenApiSpecGenerator 从运行中的应用导出契约， 不需要启动进程或外部端口。 */
@SpringBootTest
@AutoConfigureMockMvc
@EnabledIfSystemProperty(named = "harness.gen", matches = "true")
class OpenApiSpecGenerator {

  @Autowired private MockMvc mockMvc;

  @Test
  void dumpOpenApiSpec() throws Exception {
    String yaml =
        mockMvc
            .perform(get("/v3/api-docs.yaml"))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString(StandardCharsets.UTF_8);

    Path out = Path.of("docs/api/openapi.yaml");
    Files.createDirectories(out.getParent());
    Files.writeString(out, yaml, StandardCharsets.UTF_8);
    System.out.println("OpenAPI spec written to " + out.toAbsolutePath());
  }
}
