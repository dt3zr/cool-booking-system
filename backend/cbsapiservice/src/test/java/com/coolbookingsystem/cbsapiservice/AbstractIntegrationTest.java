package com.coolbookingsystem.cbsapiservice;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Base class for integration tests: the whole application against a real,
 * Flyway-migrated PostgreSQL. Subclasses share one context and one container.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(AbstractIntegrationTest.PostgresConfiguration.class)
public abstract class AbstractIntegrationTest {

	@Autowired
	protected MockMvc mockMvc;

	@TestConfiguration(proxyBeanMethods = false)
	static class PostgresConfiguration {

		// Keep the version in step with compose.yaml.
		@Bean
		@ServiceConnection
		PostgreSQLContainer postgres() {
			return new PostgreSQLContainer("postgres:18.7-alpine");
		}

	}

}
