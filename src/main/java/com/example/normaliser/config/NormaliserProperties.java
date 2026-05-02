package com.example.normaliser.config;

import lombok.Getter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * Configuration properties for job title normalisation.
 *
 * <p>Defines the set of canonical job titles used for matching and the
 * minimum similarity score required to consider a match valid.</p>
 *
 * <p>The {@code minScore} must be between 0.0 and 1.0, where higher values
 * require closer matches.</p>
 */
@Getter
@ConfigurationProperties(prefix = "normaliser")
public class NormaliserProperties {
	
	/**
	 * Canonical job titles used as the reference set for matching.
	 */
	private final List<String> titles;
	/**
	 * Minimum similarity threshold (0.0–1.0) required for a match.
	 */
	private final double minScore;
	
	public NormaliserProperties(List<String> titles, double minScore) {
		
		if (titles == null || titles.isEmpty()) {
			throw new IllegalArgumentException("Titles must not be null or empty");
		}
		
		if (minScore < 0.0 || minScore > 1.0) {
			throw new IllegalArgumentException("minScore must be between 0.0 and 1.0");
		}
		
		this.titles = List.copyOf(titles);
		this.minScore = minScore;
	}
}