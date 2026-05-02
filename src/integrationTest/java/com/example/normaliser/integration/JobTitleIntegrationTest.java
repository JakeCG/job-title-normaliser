package com.example.normaliser.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class JobTitleIntegrationTest {
	
	@Autowired
	private MockMvc mockMvc;
	
	@Test
	void shouldReturnNormalisedJobTitle() throws Exception {
		mockMvc.perform(post("/api/job-titles/normalise")
								.contentType(APPLICATION_JSON)
								.content("""
                                { "input": "Senior Java Engineer" }
                                """))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.result").value("Software Engineer"));
	}
	
	@Test
	void shouldReturn404WhenNoMatchExists() throws Exception {
		mockMvc.perform(post("/api/job-titles/normalise")
								.contentType(APPLICATION_JSON)
								.content("""
                                { "input": "Unknown Alien Job" }
                                """))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404))
				.andExpect(jsonPath("$.error").value("Not Found"))
				.andExpect(jsonPath("$.message").value("No matching job title"));
	}
	
	@Test
	void shouldReturn400ForInvalidInput() throws Exception {
		mockMvc.perform(post("/api/job-titles/normalise")
								.contentType(APPLICATION_JSON)
								.content("""
                                { "input": "" }
                                """))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400))
				.andExpect(jsonPath("$.error").value("Validation Error"))
				.andExpect(jsonPath("$.message").exists());
	}
}