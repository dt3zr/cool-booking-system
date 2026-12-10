package com.coolbookingsystem.cbsapiservice.events;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.coolbookingsystem.cbsapiservice.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;

class CategoryApiTests extends AbstractIntegrationTest {

	@Test
	void returnsTheSeededCategoriesInDisplayOrder() throws Exception {
		mockMvc.perform(get("/api/categories"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[*].label", contains("Concert", "Theatre", "Musical", "Comedy", "Sports", "Dance",
					"Orchestra / Classical Music", "Family Entertainment", "Art / Exhibition", "Lifestyle / Leisure",
					"Workshops / Education", "Other")))
			.andExpect(jsonPath("$[*].active", everyItem(is(true))));
	}

}
