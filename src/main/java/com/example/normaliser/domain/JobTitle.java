package com.example.normaliser.domain;

/**
 * Domain object representing a job title.
 *
 * <p>Encapsulates the raw job title input and provides utility methods
 * for normalisation used during matching.</p>
 */
public record JobTitle(String value) {
	
	/**
	 * Returns a normalised representation of the job title.
	 *
	 * <p>Currently normalisation consists of converting the value to lowercase.
	 * This is used for case-insensitive comparison during matching.</p>
	 *
	 * @return the normalised job title
	 */
	public String normalised() {
		return value.toLowerCase();
	}
}