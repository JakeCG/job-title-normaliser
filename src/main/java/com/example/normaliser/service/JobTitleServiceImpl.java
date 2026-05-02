package com.example.normaliser.service;

import com.example.normaliser.domain.JobTitle;
import com.example.normaliser.matcher.JobTitleMatcher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class JobTitleServiceImpl implements JobTitleService {
	
	private final JobTitleMatcher matcher;
	
	@Override
	public Optional<JobTitle> matchTitle(JobTitle input) {
		
		log.debug("Delegating job title '{}' to matcher", input.value());
		
		return matcher.matchTitle(input);
	}
}