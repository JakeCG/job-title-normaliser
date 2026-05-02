package com.example.normaliser.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class NormaliserPropertiesTest {
	
	@Test
	void shouldCreateSuccessfullyWithValidValues() {
		NormaliserProperties props = new NormaliserProperties(
				List.of("engineer", "developer"),
				0.8
		);
		
		assertThat(props.getTitles()).containsExactly("engineer", "developer");
		assertThat(props.getMinScore()).isEqualTo(0.8);
	}
	
	@ParameterizedTest
	@MethodSource("invalidTitleCases")
	void shouldThrowExceptionWhenTitlesInvalid(List<String> titles) {
		assertThatThrownBy(() -> new NormaliserProperties(titles, 0.5))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessage("Titles must not be null or empty");
	}
	
	static Stream<List<String>> invalidTitleCases() {
		return Stream.of(
				null,
				List.of()
		);
	}
	
	@ParameterizedTest
	@MethodSource("invalidScoreCases")
	void shouldThrowExceptionWhenMinScoreInvalid(double minScore) {
		assertThatThrownBy(() -> new NormaliserProperties(List.of("Software Engineer"), minScore))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessage("minScore must be between 0.0 and 1.0");
	}
	
	static Stream<Double> invalidScoreCases() {
		return Stream.of(
				-0.1,
				1.5
		);
	}
}