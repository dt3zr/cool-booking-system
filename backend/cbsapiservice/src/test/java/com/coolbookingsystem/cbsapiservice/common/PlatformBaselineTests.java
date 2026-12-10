package com.coolbookingsystem.cbsapiservice.common;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.coolbookingsystem.cbsapiservice.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;

class PlatformBaselineTests extends AbstractIntegrationTest {

	@Autowired
	private JdbcClient jdbc;

	@Test
	void createsTheSessionTables() {
		assertThat(jdbc.sql("SELECT count(*) FROM spring_session").query(Long.class).single()).isZero();
		assertThat(jdbc.sql("SELECT count(*) FROM spring_session_attributes").query(Long.class).single()).isZero();
	}

	@ParameterizedTest
	@ValueSource(strings = { "/", "/api/categories", "/api/unknown", "/assets/missing.js" })
	void sendsSecurityHeaders(String path) throws Exception {
		mockMvc.perform(get(path))
			.andExpect(header().string("Content-Security-Policy", containsString("frame-ancestors 'none'")))
			.andExpect(header().string("Content-Security-Policy", containsString("https://challenges.cloudflare.com")))
			.andExpect(header().string("X-Content-Type-Options", "nosniff"))
			.andExpect(header().string("Referrer-Policy", "strict-origin-when-cross-origin"));
	}

	@Test
	void allowsInlineStylesOnlyForSwaggerUi() throws Exception {
		mockMvc.perform(get("/api/docs/swagger-ui/index.html"))
			.andExpect(status().isOk())
			.andExpect(header().string("Content-Security-Policy", containsString("'unsafe-inline'")));
		mockMvc.perform(get("/api/categories"))
			.andExpect(header().string("Content-Security-Policy", not(containsString("'unsafe-inline'"))));
	}

	@Test
	void reportsUnknownApiPathsAsProblemDetail() throws Exception {
		mockMvc.perform(get("/api/unknown"))
			.andExpect(status().isNotFound())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.status").value(404));
	}

	@Test
	void reportsUnsupportedMethodsAsProblemDetail() throws Exception {
		mockMvc.perform(post("/api/categories"))
			.andExpect(status().isMethodNotAllowed())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
	}

	@Test
	void servesTheOpenApiDescription() throws Exception {
		mockMvc.perform(get("/api/docs"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.paths['/api/categories'].get").exists());
	}

}
