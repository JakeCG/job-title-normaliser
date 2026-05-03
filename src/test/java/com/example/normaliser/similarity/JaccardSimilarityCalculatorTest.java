package com.example.normaliser.similarity;

import com.example.normaliser.domain.JobTitle;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class JaccardSimilarityCalculatorTest {
	
	private final JaccardSimilarityCalculator calculator = new JaccardSimilarityCalculator();
	
	@ParameterizedTest
	@MethodSource("cases")
	void shouldCalculateSimilarityCorrectly(
			String input,
			String target,
			double expectedScore
	) {
		double result = calculator.calculateSimilarity(
				new JobTitle(input),
				new JobTitle(target)
		);
		
		assertThat(result).isCloseTo(expectedScore, within(0.01));
	}
	
	static Stream<Arguments> cases() {
		return Stream.of(
				
				Arguments.of(
						"software engineer",
						"software engineer",
						1.0
				),
				
				Arguments.of(
						"developer",
						"accountant",
						0.0
				),
				
				Arguments.of(
						"java developer",
						"java engineer",
						0.3333
				),
				
				Arguments.of(
						"senior java engineer",
						"java engineer",
						1.0
				),
				
				Arguments.of(
						"Senior Java-Engineer!!!",
						"java engineer",
						1.0
				),
				
				Arguments.of(
						"senior lead principal",
						"junior mid lead",
						1.0
				)
		);
	}
}