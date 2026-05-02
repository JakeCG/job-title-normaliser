package com.example.normaliser.similarity;

import com.example.normaliser.domain.JobTitle;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Computes similarity between job titles using a domain-adapted Jaccard algorithm.
 *
 * <p>The algorithm:
 * <ul>
 *   <li>normalises input (lowercase, removes punctuation and hyphens)</li>
 *   <li>removes domain-specific stopwords (e.g. seniority levels like "senior", "lead")</li>
 *   <li>tokenises remaining words</li>
 *   <li>computes Jaccard similarity (intersection over union)</li>
 * </ul>
 *
 * <p>This intentionally ignores seniority and ranking terms so that titles
 * like "Senior Software Engineer" and "Software Engineer" are treated as similar.
 */
public class JaccardSimilarityCalculator implements SimilarityCalculator {
	
	@Override
	public double calculateSimilarity(JobTitle input, JobTitle target) {
		
		Set<String> normalisedInput = tokenize(input.normalised());
		Set<String> normalisedOutput = tokenize(target.normalised());
		
		if (normalisedInput.isEmpty() && normalisedOutput.isEmpty()) {
			return 1.0;
		}
		
		Set<String> intersection = new HashSet<>(normalisedInput);
		intersection.retainAll(normalisedOutput);
		
		Set<String> union = new HashSet<>(normalisedInput);
		union.addAll(normalisedOutput);
		
		return (double) intersection.size() / union.size();
	}
	
	private Set<String> tokenize(String input) {
		return Arrays.stream(
						input.replaceAll("-", " ")
								.replaceAll("[^a-zA-Z0-9 ]", "")
								.toLowerCase()
								.split("\\s+"))
					   .filter(s -> !s.isBlank())
					   .filter(s -> !STOPWORDS.contains(s))
					   .collect(Collectors.toSet());
	}
	
	private static final Set<String> STOPWORDS = Set.of(
			"graduate",
			"junior",
			"mid",
			"midlevel",
			"mid-level",
			"senior",
			"lead",
			"principal",
			"chief"
	);
}
