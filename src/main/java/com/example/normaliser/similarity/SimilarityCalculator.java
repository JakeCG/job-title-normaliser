package com.example.normaliser.similarity;

import com.example.normaliser.domain.JobTitle;

public interface SimilarityCalculator {
	double calculateSimilarity(JobTitle input, JobTitle target);
}
