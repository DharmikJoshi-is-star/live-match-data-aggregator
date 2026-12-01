package com.lmda.app.support;

import java.util.Map;
import org.testcontainers.postgresql.PostgreSQLContainer;

public final class TestPostgres {

  public static final PostgreSQLContainer CONTAINER =
      new PostgreSQLContainer("postgres:16-alpine")
          .withDatabaseName("aggregator")
          .withUsername("test")
          .withPassword("test");

  static {
    CONTAINER.start();
  }

  private TestPostgres() {}

  public static Map<String, Object> datasourceProperties() {
    return Map.of(
        "spring.datasource.url", CONTAINER.getJdbcUrl(),
        "spring.datasource.username", CONTAINER.getUsername(),
        "spring.datasource.password", CONTAINER.getPassword());
  }
}
