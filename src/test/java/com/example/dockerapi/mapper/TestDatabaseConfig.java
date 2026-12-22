package com.example.dockerapi.mapper;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.utility.MountableFile;

/** テストの時だけ使う PostgreSQL。テストが終わると自動で消える */
@TestConfiguration(proxyBeanMethods = false)
class TestDatabaseConfig {

    @Bean
    @ServiceConnection // 接続先を、この DB に自動で切り替える
    PostgreSQLContainer<?> postgres() {
        return new PostgreSQLContainer<>("postgres:16")
                .withCopyFileToContainer(
                        MountableFile.forClasspathResource("db/init/01_schema.sql"),
                        "/docker-entrypoint-initdb.d/01_schema.sql")
                .withCopyFileToContainer(
                        MountableFile.forClasspathResource("db/init/02_data.sql"),
                        "/docker-entrypoint-initdb.d/02_data.sql");
    }
}
