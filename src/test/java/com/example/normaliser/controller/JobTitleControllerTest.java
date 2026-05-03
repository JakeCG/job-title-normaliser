package com.example.normaliser.controller;

import com.example.normaliser.domain.JobTitle;
import com.example.normaliser.service.JobTitleService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;
import java.util.stream.Stream;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(JobTitleController.class)
class JobTitleControllerTest {
	
	@Autowired
	private MockMvc mockMvc;
	
	@MockitoBean
	private JobTitleService service;
	
	@ParameterizedTest
	@MethodSource("successCases")
	void shouldReturn200(String input, JobTitle serviceResponse, String expectedBody) throws Exception {
		
		when(service.matchTitle(any(JobTitle.class)))
				.thenReturn(Optional.of(serviceResponse));
		
		mockMvc.perform(post("/api/job-titles/normalise")
								.contentType(MediaType.APPLICATION_JSON)
								.content("""
											{ "input": "%s" }
											""".formatted(input)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.result").value(expectedBody));
	}
	
	private static Stream<Arguments> successCases() {
		return Stream.of(
				Arguments.of("engineer", new JobTitle("Software Engineer"), "Software Engineer")
		);
	}
	
	@Test
	void shouldReturn404WhenNoMatchFound() throws Exception {
		
		when(service.matchTitle(any(JobTitle.class)))
				.thenReturn(Optional.empty());
		
		mockMvc.perform(post("/api/job-titles/normalise")
								.contentType(MediaType.APPLICATION_JSON)
								.content("""
											{ "input": "unknown" }
											"""))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404))
				.andExpect(jsonPath("$.error").value("Not Found"))
				.andExpect(jsonPath("$.message").value("No matching job title"));
	}
	
	@Test
	void shouldReturn400WhenInputIsInvalid() throws Exception {
		
		mockMvc.perform(post("/api/job-titles/normalise")
								.contentType(MediaType.APPLICATION_JSON)
								.content("{ \"input\": \"\" }"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400))
				.andExpect(jsonPath("$.error").value("Validation Error"));
	}
}