package com.example.normaliser.controller;

import com.example.normaliser.domain.JobTitle;
import com.example.normaliser.dto.JobTitleRequest;
import com.example.normaliser.service.JobTitleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;


/**
 * REST controller for job title normalisation.
 *
 * <p>Provides an endpoint to match a given job title input against a set
 * of canonical titles using similarity-based matching.</p>
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/job-titles")
public class JobTitleController {
	
	private final JobTitleService service;
	
	
	/**
	 * Normalises a job title by matching it against known canonical titles.
	 *
	 * <p>Returns the closest matching title if the similarity score meets
	 * the configured threshold.</p>
	 *
	 * <p>Responses:</p>
	 * <ul>
	 *  <li>200 OK – matching job title found</li>
	 *  <li>404 Not Found – no match meets the required similarity threshold</li>
	 * </ul>
	 *
	 * @param request the request containing the raw job title input
	 *                (e.g. "Software Engineer")
	 * @return the canonical job title if a match is found
	 * @throws ResponseStatusException if no match meets the minimum similarity threshold
	 */
	@PostMapping("/normalise")
	public ResponseEntity<Map<String, String>> normalise(@RequestBody @Valid JobTitleRequest request) {
		
		log.debug("Incoming request: input='{}'", request.input());
		
		return service.matchTitle(new JobTitle(request.input()))
					   .map(job -> ResponseEntity.ok(Map.of("result", job.value())))
					   .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No matching job title"));
	}
}