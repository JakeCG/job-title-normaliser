package com.example.normaliser.matcher;

import com.example.normaliser.domain.JobTitle;
import com.example.normaliser.similarity.SimilarityCalculator;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class JobTitleMatcherImplTest {
	
	SimilarityCalculator calculator = mock(SimilarityCalculator.class);
	
	@ParameterizedTest
	@MethodSource("matchCases")
	void shouldMatchCorrectly(
			List<String> candidates,
			double[] similarityScores,
			double threshold,
			String input,
			String expectedMatch
	) {
		when(calculator.calculateSimilarity(any(), any()))
				.thenAnswer(invocation -> {
					return similarityScores[callCount++];
				});
		
		JobTitleMatcher matcher = new JobTitleMatcherImpl(
				candidates,
				calculator,
				threshold
		);
		
		Optional<JobTitle> result = matcher.matchTitle(new JobTitle(input));
		
		if (expectedMatch == null) {
			assertThat(result).isEmpty();
		} else {
			assertThat(result).contains(new JobTitle(expectedMatch));
		}
		
		callCount = 0;
	}
	
	static int callCount = 0;
	
	static Stream<Arguments> matchCases() {
		return Stream.of(
				
				Arguments.of(
						List.of("junior engineer", "software engineer"),
						new double[]{0.2, 0.9},
						0.5,
						"engineer",
						"software engineer"
				),
				
				Arguments.of(
						List.of("engineer", "developer"),
						new double[]{0.2, 0.3},
						0.8,
						"engineer",
						null
				),
				
				Arguments.of(
						List.of("dev", "software engineer"),
						new double[]{0.8, 0.8},
						0.5,
						"engineer",
						"software engineer"
				)
		);
	}

	@ParameterizedTest
	@MethodSource("nullInputCases")
	void shouldThrowOnNullInput(List<String> candidates) {
		JobTitleMatcher matcher = new JobTitleMatcherImpl(
				candidates,
				calculator,
				0.5
		);
		
		assertThatThrownBy(() -> matcher.matchTitle(null))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessage("Input title cannot be null");
	}
	
	static Stream<List<String>> nullInputCases() {
		return Stream.of(List.of("engineer"));
	}
	
	@ParameterizedTest
	@MethodSource("invalidConstructorCases")
	void shouldRejectInvalidConstructor(
			List<String> titles,
			SimilarityCalculator calc,
			double threshold
	) {
		assertThatThrownBy(() ->
								   new JobTitleMatcherImpl(titles, calc, threshold)
		).isInstanceOf(IllegalArgumentException.class);
	}
	
	static Stream<Arguments> invalidConstructorCases() {
		SimilarityCalculator calc = mock(SimilarityCalculator.class);
		
		return Stream.of(
				Arguments.of(List.of(), calc, 0.5),
				Arguments.of(null, calc, 0.5),
				Arguments.of(List.of("engineer"), null, 0.5),
				Arguments.of(List.of("engineer"), calc, -1.0),
				Arguments.of(List.of("engineer"), calc, 2.0)
		);
	}
}