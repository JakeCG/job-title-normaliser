package com.example.normaliser.matcher;

import com.example.normaliser.domain.JobTitle;

import java.util.Optional;

public interface JobTitleMatcher {
	Optional<JobTitle> matchTitle(JobTitle input);
}
