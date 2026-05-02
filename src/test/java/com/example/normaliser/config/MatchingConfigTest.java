package com.example.normaliser.config;

import com.example.normaliser.matcher.JobTitleMatcher;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@SpringBootTest
class MatchingConfigTest {
	
	@Autowired
	private JobTitleMatcher jobTitleMatcher;
	
	@Test
	void contextLoads() {
	}
	
	@Test
	void jobTitleMatcherShouldBeWiredCorrectly() {
		assertThat(jobTitleMatcher).isNotNull();
		assertThat(jobTitleMatcher).isInstanceOf(JobTitleMatcher.class);
	}
}
