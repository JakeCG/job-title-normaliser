package com.example.normaliser.exception.handler;

import com.example.normaliser.controller.JobTitleController;
import com.example.normaliser.service.JobTitleService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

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
				.thenReturn(Optional.empty());
		
		mockMvc.perform(post("/api/job-titles/normalise")
								.contentType(MediaType.APPLICATION_JSON)
								.content("{ \"input\": \"unknown\" }"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404))
				.andExpect(jsonPath("$.error").value("Not Found"))
				.andExpect(jsonPath("$.message").value("No matching job title"));
	}
	
	@Test
	void shouldHandleValidationException() throws Exception {
		
		mockMvc.perform(post("/api/job-titles/normalise")
								.contentType(MediaType.APPLICATION_JSON)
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
								.contentType(MediaType.APPLICATION_JSON)
								.content("{ \"input\": \"engineer\" }"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400))
				.andExpect(jsonPath("$.error").value("Bad Request"))
				.andExpect(jsonPath("$.message").value("bad input"));
	}
}