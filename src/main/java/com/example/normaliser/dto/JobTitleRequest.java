package com.example.normaliser.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Request payload for job title normalisation.
 *
 * @param input the raw job title to be normalised (must not be blank)
 */
public record JobTitleRequest(
		
		@NotBlank(message = "Input must not be blank")
		String input

) {}