package com.coolbookingsystem.cbsapiservice.common;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.coolbookingsystem.cbsapiservice.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Uses the stand-in files under {@code src/test/resources/static}. */
class SpaRoutingTests extends AbstractIntegrationTest {

	private static final String SPA_MARKER = "spa-test-index";

	@Test
	void forwardsTheRootToIndexHtml() throws Exception {
		mockMvc.perform(get("/")).andExpect(forwardedUrl("/index.html"));
	}

	@ParameterizedTest
	@ValueSource(strings = { "/index.html", "/events", "/events/some-slug", "/events/some-slug/report",
			"/my-events/42/edit", "/ops/reports", "/no/such/page" })
	void servesIndexHtmlForBrowserRoutes(String path) throws Exception {
		mockMvc.perform(get(path))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString(SPA_MARKER)));
	}

	@ParameterizedTest
	@ValueSource(strings = { "/api", "/api/unknown", "/assets/missing.js", "/assets/missing", "/missing.png" })
	void keepsNotFoundForApiPathsAndMissingFiles(String path) throws Exception {
		mockMvc.perform(get(path)).andExpect(status().isNotFound());
	}

	@Test
	void cachesHashedAssets() throws Exception {
		mockMvc.perform(get("/assets/app.js"))
			.andExpect(status().isOk())
			.andExpect(header().string("Cache-Control", containsString("immutable")));
	}

}
