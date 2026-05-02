package com.example.normaliser.config;

import com.example.normaliser.matcher.JobTitleMatcher;
import com.example.normaliser.matcher.JobTitleMatcherImpl;
import com.example.normaliser.similarity.JaccardSimilarityCalculator;
import com.example.normaliser.similarity.SimilarityCalculator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Spring configuration for job title matching components.
 *
 * <p>Wires together the similarity calculator and matcher using
 * application configuration.</p>
 */
@Configuration
public class MatchingConfig {
	
	@Bean
	public SimilarityCalculator similarityCalculator() {
		return new JaccardSimilarityCalculator();
	}
	
	/**
	 * Creates the JobTitleMatcher bean using configured titles and similarity threshold.
	 *
	 * @param normaliserProperties configuration containing canonical job titles and minimum score
	 * @param similarityCalculator strategy used to compute similarity between strings
	 * @return a JobTitleMatcher implementation
	 */
	@Bean
	public JobTitleMatcher jobTitleMatcher(
			NormaliserProperties normaliserProperties,
			SimilarityCalculator similarityCalculator
	) {
		return new JobTitleMatcherImpl(
				normaliserProperties.getTitles(),
				similarityCalculator,
				normaliserProperties.getMinScore()
		);
	}
}
