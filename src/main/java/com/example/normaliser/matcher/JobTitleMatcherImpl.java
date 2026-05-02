package com.example.normaliser.matcher;

import com.example.normaliser.domain.JobTitle;
import com.example.normaliser.similarity.SimilarityCalculator;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Optional;

/**
 * Finds the best matching canonical job title for a given input using
 * a similarity score.
 *
 * <p>The matcher:
 * <ul>
 *   <li>computes similarity against a fixed set of candidate titles</li>
 *   <li>selects the highest scoring match</li>
 *   <li>applies a configurable threshold; returns empty if below it</li>
 *   <li>breaks ties by preferring longer titles</li>
 * </ul>
 */
@Slf4j
public class JobTitleMatcherImpl implements JobTitleMatcher {
	
	private final List<JobTitle> candidates;
	private final SimilarityCalculator similarityCalculator;
	private final double threshold;
	
	public JobTitleMatcherImpl(
			List<String> titles,
			SimilarityCalculator calculator,
			double threshold
	) {
		if (titles == null || titles.isEmpty()) {
			throw new IllegalArgumentException("Titles cannot be null or empty");
		}
		
		if (calculator == null) {
			throw new IllegalArgumentException("SimilarityCalculator cannot be null");
		}
		
		if (threshold < 0.0 || threshold > 1.0) {
			throw new IllegalArgumentException("Threshold must be between 0 and 1");
		}
		
		this.candidates = titles.stream().map(JobTitle::new).toList();
		this.similarityCalculator = calculator;
		this.threshold = threshold;
	}
	
	private static final double EPSILON = 1e-6;
	
	@Override
	public Optional<JobTitle> matchTitle(JobTitle title) {
		
		if (title == null) {
			throw new IllegalArgumentException("Input title cannot be null");
		}
		
		log.debug("Starting match for input='{}'", title.value());
		
		JobTitle bestMatch = null;
		double bestMatchScore = -1;
		
		for (JobTitle candidate : candidates) {
			
			double score = similarityCalculator.calculateSimilarity(title, candidate);
			
			log.debug("Comparing '{}' vs '{}' => score={}",
					title.value(),
					candidate.value(),
					score);
			
			if (score > bestMatchScore) {
				bestMatchScore = score;
				bestMatch = candidate;
				
			} else if (Math.abs(score - bestMatchScore) < EPSILON && bestMatch != null) {
				bestMatch = tieBreak(bestMatch, candidate);
			}
		}
		
		if (bestMatch == null || bestMatchScore < threshold) {
			
			log.warn("No match for input='{}' (bestScore={})",
					title.value(),
					bestMatchScore);
			
			return Optional.empty();
		}
		
		return Optional.of(bestMatch);
	}
	
	private JobTitle tieBreak(JobTitle bestMatch, JobTitle candidate) {
		
		if (candidate.value().length() > bestMatch.value().length()) {
			return candidate;
		}
		
		return bestMatch;
	}
}
