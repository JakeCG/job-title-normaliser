package com.example.normaliser.service;

import com.example.normaliser.domain.JobTitle;

import java.util.Optional;

public interface JobTitleService {
	Optional<JobTitle> matchTitle(JobTitle title);
}
