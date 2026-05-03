package com.example.normaliser.exception.handler;

import com.example.normaliser.controller.JobTitleController;
import com.example.normaliser.exception.NotFoundException;
import com.example.normaliser.service.JobTitleService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(JobTitleController.class)
@Import(GlobalExceptionHandler.class)
class GlobalExceptionHandlerTest {
	
	@Autowired
	private MockMvc mockMvc;
	
	@MockitoBean
	private JobTitleService service;
	
	@Test
	void shouldHandleNotFound() throws Exception {
		
		when(service.matchTitle(any()))
				.thenThrow(new NotFoundException("No matching job title"));
		
		mockMvc.perform(post("/api/job-titles/normalise")
								.contentType(APPLICATION_JSON)
								.content("{ \"input\": \"unknown\" }"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404))
				.andExpect(jsonPath("$.error").value("Not Found"))
				.andExpect(jsonPath("$.message").value("No matching job title"));
	}
	
	@Test
	void shouldHandleValidationException() throws Exception {
		
		mockMvc.perform(post("/api/job-titles/normalise")
								.contentType(APPLICATION_JSON)
								.content("{ \"input\": \"\" }"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400))
				.andExpect(jsonPath("$.error").value("Validation Error"))
				.andExpect(jsonPath("$.message").exists());
	}
	
	@Test
	void shouldHandleIllegalArgumentException() throws Exception {
		
		when(service.matchTitle(any()))
				.thenThrow(new IllegalArgumentException("bad input"));
		
		mockMvc.perform(post("/api/job-titles/normalise")
								.contentType(APPLICATION_JSON)
								.content("{ \"input\": \"engineer\" }"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400))
				.andExpect(jsonPath("$.error").value("Bad Request"))
				.andExpect(jsonPath("$.message").value("bad input"));
	}
	
	@Test
	void shouldHandleGenericException() throws Exception {
		
		when(service.matchTitle(any()))
				.thenThrow(new RuntimeException(""));
		
		mockMvc.perform(post("/api/job-titles/normalise")
								.contentType(APPLICATION_JSON)
								.content("{ \"input\": \"engineer\" }"))
				.andExpect(status().isInternalServerError())
				.andExpect(jsonPath("$.status").value(500))
				.andExpect(jsonPath("$.error").value("Internal Server Error"))
				.andExpect(jsonPath("$.message").value("An unexpected error occurred"));
	}
}