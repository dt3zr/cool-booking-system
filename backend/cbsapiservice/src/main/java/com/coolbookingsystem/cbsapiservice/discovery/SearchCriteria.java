package com.coolbookingsystem.cbsapiservice.discovery;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.coolbookingsystem.cbsapiservice.common.FieldViolation;
import com.coolbookingsystem.cbsapiservice.common.InvalidRequestException;

/**
 * A validated catalogue search. A null keyword or date and an empty list mean "no
 * constraint". Dates are Singapore calendar dates, both inclusive (BR-15).
 */
record SearchCriteria(String keyword, List<String> categories, List<Region> regions, LocalDate from, LocalDate to,
		Sort sort, int page) {

	enum Sort {

		DATE, RECENT

	}

	/**
	 * Validates the raw query parameters, reporting every invalid one at once.
	 * @throws InvalidRequestException if any parameter is invalid
	 */
	static SearchCriteria parse(String q, List<String> category, List<String> region, String from, String to,
			String sort, String page) {
		List<FieldViolation> errors = new ArrayList<>();

		// PostgreSQL text cannot hold NUL, so it can't match anything.
		String keyword = q == null ? "" : q.replace("\0", "").strip();
		List<String> categories = present(category);
		List<Region> regions = new ArrayList<>();
		for (String value : present(region)) {
			try {
				regions.add(Region.valueOf(value));
			}
			catch (IllegalArgumentException ex) {
				errors.add(new FieldViolation("region", "Choose a region from the list."));
				break;
			}
		}

		LocalDate fromDate = date("from", from, errors);
		LocalDate toDate = date("to", to, errors);
		if (fromDate != null && toDate != null && toDate.isBefore(fromDate)) {
			errors.add(new FieldViolation("to", "The end date can't be before the start date."));
		}

		Sort order = Sort.DATE;
		if (sort != null && !sort.isBlank()) {
			switch (sort.toLowerCase(Locale.ROOT)) {
				case "date" -> order = Sort.DATE;
				case "recent" -> order = Sort.RECENT;
				default -> errors.add(new FieldViolation("sort", "Sort by date or recent."));
			}
		}

		int pageNumber = 1;
		if (page != null && !page.isBlank()) {
			try {
				pageNumber = Integer.parseInt(page);
			}
			catch (NumberFormatException ex) {
				pageNumber = 0;
			}
			if (pageNumber < 1) {
				errors.add(new FieldViolation("page", "The page must be a whole number, 1 or higher."));
			}
		}

		if (!errors.isEmpty()) {
			throw new InvalidRequestException(errors);
		}
		return new SearchCriteria(keyword.isEmpty() ? null : keyword, categories, List.copyOf(regions), fromDate,
				toDate, order, pageNumber);
	}

	private static List<String> present(List<String> values) {
		if (values == null) {
			return List.of();
		}
		return values.stream().map(value -> value.replace("\0", "").strip()).filter(value -> !value.isEmpty()).toList();
	}

	private static LocalDate date(String field, String value, List<FieldViolation> errors) {
		if (value == null || value.isBlank()) {
			return null;
		}
		try {
			LocalDate date = LocalDate.parse(value);
			// Years that PostgreSQL and the interface can both represent.
			if (date.getYear() >= 1 && date.getYear() <= 9999) {
				return date;
			}
		}
		catch (DateTimeParseException ex) {
			// Reported below.
		}
		errors.add(new FieldViolation(field, "Enter a valid date."));
		return null;
	}

}
