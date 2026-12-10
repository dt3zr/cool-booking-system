package com.coolbookingsystem.cbsapiservice.common;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

class ApiExceptionHandlerTests {

	private final MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new SampleController())
		.setControllerAdvice(new ApiExceptionHandler())
		.build();

	@Test
	void listsBodyFieldErrors() throws Exception {
		mockMvc.perform(post("/sample").contentType(MediaType.APPLICATION_JSON).content("{\"title\":\" \"}"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.errors[0].field").value("title"))
			.andExpect(jsonPath("$.errors[0].message").value("Enter a title."));
	}

	@Test
	void listsParameterErrors() throws Exception {
		mockMvc.perform(get("/sample").param("page", "0"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.errors[0].field").value("page"));
	}

	@Test
	void hidesTheCauseOfUnexpectedFailures() throws Exception {
		mockMvc.perform(get("/sample/failure"))
			.andExpect(status().isInternalServerError())
			.andExpect(jsonPath("$.detail").value("An unexpected error occurred."));
	}

	record SampleRequest(@NotBlank(message = "Enter a title.") String title) {
	}

	@RestController
	static class SampleController {

		@PostMapping("/sample")
		void create(@Valid @RequestBody SampleRequest request) {
		}

		@GetMapping("/sample")
		void list(@RequestParam("page") @Min(1) int page) {
		}

		@GetMapping("/sample/failure")
		void fail() {
			throw new IllegalStateException("secret internal detail");
		}

	}

}
