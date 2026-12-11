package com.coolbookingsystem.cbsapiservice.discovery;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.test.web.servlet.ResultActions;

/** Catalogue search (TR-13, AC-03, AC-04). */
class EventSearchApiTests extends AbstractDiscoveryTest {

	/** Searches with alternating parameter names and values. */
	private ResultActions search(String... params) throws Exception {
		var request = get("/api/events");
		for (int i = 0; i < params.length; i += 2) {
			request.param(params[i], params[i + 1]);
		}
		return mockMvc.perform(request).andExpect(status().isOk());
	}

	private void assertSlugs(ResultActions result, String... slugs) throws Exception {
		result.andExpect(jsonPath("$.total").value(slugs.length));
		if (slugs.length == 0) {
			result.andExpect(jsonPath("$.items", empty()));
		}
		else {
			result.andExpect(jsonPath("$.items[*].slug", contains(slugs)));
		}
	}

	@Test
	void returnsTheCardFields() throws Exception {
		event("show").title("The Show")
			.summary("Short")
			.venue("Hall", "1 Road")
			.between("2027-02-01T19:00", "2027-02-01T22:00")
			.save();

		search().andExpect(jsonPath("$.page").value(1))
			.andExpect(jsonPath("$.pageSize").value(12))
			.andExpect(jsonPath("$.total").value(1))
			.andExpect(jsonPath("$.items[0].slug").value("show"))
			.andExpect(jsonPath("$.items[0].title").value("The Show"))
			.andExpect(jsonPath("$.items[0].category.key").value("concert"))
			.andExpect(jsonPath("$.items[0].category.label").value("Concert"))
			.andExpect(jsonPath("$.items[0].summary").value("Short"))
			.andExpect(jsonPath("$.items[0].startAt").value("2027-02-01T11:00:00Z"))
			.andExpect(jsonPath("$.items[0].endAt").value("2027-02-01T14:00:00Z"))
			.andExpect(jsonPath("$.items[0].venueName").value("Hall"))
			.andExpect(jsonPath("$.items[0].region").value("CENTRAL"))
			.andExpect(jsonPath("$.items[0].temporalStatus").value("UPCOMING"))
			.andExpect(header().string("Cache-Control", containsString("no-store")));
	}

	// BR-15: the selected day is [10 Jan 00:00, 11 Jan 00:00) in Singapore.
	@ParameterizedTest(name = "{0}")
	@CsvSource({ //
			"ends at the opening midnight,    2027-01-09T20:00, 2027-01-10T00:00, false",
			"ends just after it,              2027-01-09T20:00, 2027-01-10T00:01, true",
			"starts just before closing,      2027-01-10T23:59, 2027-01-11T02:00, true",
			"starts at the closing midnight,  2027-01-11T00:00, 2027-01-11T02:00, false",
			"spans the whole day,             2027-01-08T10:00, 2027-01-13T10:00, true",
			"falls inside the day,            2027-01-10T10:00, 2027-01-10T11:00, true" })
	void matchesEventsOverlappingTheSingaporeDates(String name, String start, String end, boolean matches)
			throws Exception {
		event("show").between(start, end).save();

		search("from", "2027-01-10", "to", "2027-01-10").andExpect(jsonPath("$.total").value(matches ? 1 : 0));
	}

	@Test
	void acceptsAnOpenEndedDateRange() throws Exception {
		event("early").between("2027-01-05T10:00", "2027-01-05T12:00").save();
		event("late").between("2027-03-05T10:00", "2027-03-05T12:00").save();

		assertSlugs(search("from", "2027-02-01"), "late");
		assertSlugs(search("to", "2027-02-01"), "early");
		assertSlugs(search("from", "", "to", ""), "early", "late");
	}

	// FR-CAT-09
	@Test
	void ordersByStartSoThatOngoingEventsComeFirstAndBreaksTiesById() throws Exception {
		event("upcoming-later").between("2027-03-01T10:00", "2027-03-01T12:00").save();
		event("tie-first").between("2027-02-01T10:00", "2027-02-01T12:00").save();
		event("tie-second").between("2027-02-01T10:00", "2027-02-01T11:00").save();
		event("ongoing").between("2026-12-30T10:00", "2027-04-01T12:00").save();

		assertSlugs(search(), "ongoing", "tie-first", "tie-second", "upcoming-later");
	}

	// BR-18
	@Test
	void ordersByFirstPublicationWhenSortedByRecent() throws Exception {
		event("oldest").publishedAt("2026-10-01T10:00").save();
		event("newest").publishedAt("2026-12-01T10:00").save();
		event("tie-first").publishedAt("2026-11-01T10:00").save();
		event("tie-second").publishedAt("2026-11-01T10:00").save();

		assertSlugs(search("sort", "recent"), "newest", "tie-first", "tie-second", "oldest");
	}

	// FR-CAT-02
	@ParameterizedTest
	@CsvSource({ "title-word", "summary-word", "description-word", "venue-word", "address-word", "organiser-word" })
	void searchesEveryTextField(String keyword) throws Exception {
		event("match").title("A title-word")
			.summary("A summary-word")
			.description("A description-word")
			.venue("A venue-word", "An address-word")
			.organiser("An organiser-word")
			.save();
		event("other").save();

		assertSlugs(search("q", keyword), "match");
	}

	@Test
	void searchesTheCategoryLabel() throws Exception {
		event("match").category("orchestra-classical").save();
		event("other").save();

		assertSlugs(search("q", "classical music"), "match");
	}

	@Test
	void doesNotSearchPrivateFieldsOrMarkup() throws Exception {
		event("show").contact("secret@example.com", false).save();

		assertSlugs(search("q", "secret@example.com"));
		assertSlugs(search("q", "<p>"));
	}

	// FR-CAT-03
	@Test
	void ignoresCaseAndSurroundingSpaceAndTreatsBlankAsNoKeyword() throws Exception {
		event("show").title("Marina Jazz Nights").save();

		assertSlugs(search("q", "  mARINA jAZZ  "), "show");
		assertSlugs(search("q", "   "), "show");
	}

	@ParameterizedTest
	@CsvSource(delimiter = ';', value = { "100%;percent", "snake_case;underscore", "back\\slash;backslash",
			"%;percent", "_;underscore", "\\;backslash" })
	void matchesWildcardCharactersLiterally(String keyword, String expected) throws Exception {
		event("percent").title("100% Fun").save();
		event("underscore").title("snake_case night").save();
		event("backslash").title("back\\slash").save();
		event("plain").title("100 snakeXcase backslash").save();

		assertSlugs(search("q", keyword), expected);
	}

	// FR-CAT-04, FR-CAT-06, FR-CAT-16
	@Test
	void matchesAnyValueWithinAFilterGroupAndEveryGroup() throws Exception {
		event("concert-central").title("Jazz one").between("2027-01-10T19:00", "2027-01-10T21:00").save();
		event("comedy-central").title("Jazz two")
			.category("comedy")
			.between("2027-01-11T19:00", "2027-01-11T21:00")
			.save();
		event("dance-central").title("Jazz three").category("dance").save();
		event("concert-east").title("Jazz four").region("EAST").save();
		event("concert-west").title("Jazz five").region("WEST").save();
		event("concert-later").title("Jazz six").between("2027-06-01T19:00", "2027-06-01T21:00").save();
		event("no-keyword").title("Rock").between("2027-01-10T19:00", "2027-01-10T21:00").save();

		assertSlugs(search("q", "jazz", "category", "concert", "category", "comedy", "region", "CENTRAL", "from",
				"2027-01-01", "to", "2027-01-31"), "concert-central", "comedy-central");

		search("region", "EAST", "region", "WEST")
			.andExpect(jsonPath("$.items[*].slug", containsInAnyOrder("concert-east", "concert-west")));
	}

	@Test
	void matchesNothingForAnUnknownCategory() throws Exception {
		event("show").save();

		assertSlugs(search("category", "no-such-category"));
	}

	// FR-CAT-07, FR-CAT-10
	@Test
	void returnsBoundedPagesWithTheFullCount() throws Exception {
		for (int i = 1; i <= 13; i++) {
			event("show-" + i).save();
		}

		search().andExpect(jsonPath("$.items", hasSize(12))).andExpect(jsonPath("$.total").value(13));
		search("page", "2").andExpect(jsonPath("$.items[*].slug", contains("show-13")))
			.andExpect(jsonPath("$.page").value(2))
			.andExpect(jsonPath("$.total").value(13));
		search("page", "99").andExpect(jsonPath("$.items", empty())).andExpect(jsonPath("$.total").value(13));
		search("page", String.valueOf(Integer.MAX_VALUE)).andExpect(jsonPath("$.items", empty()));
	}

	@ParameterizedTest
	@CsvSource({ //
			"region, SOUTH", //
			"region, central", //
			"sort, price", //
			"page, 0", //
			"page, -1", //
			"page, two", //
			"from, 10-01-2027", //
			"from, +999999-01-01", //
			"to, 2027-02-30" })
	void rejectsInvalidParameters(String field, String value) throws Exception {
		mockMvc.perform(get("/api/events").param(field, value))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.errors[*].field", contains(field)));
	}

	@Test
	void rejectsAnEndDateBeforeTheStartDate() throws Exception {
		mockMvc.perform(get("/api/events").param("from", "2027-01-10").param("to", "2027-01-09"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.errors[0].field").value("to"))
			.andExpect(jsonPath("$.errors[0].message").value("The end date can't be before the start date."));
	}

	@Test
	void reportsEveryInvalidParameterAtOnce() throws Exception {
		mockMvc.perform(get("/api/events").param("sort", "price").param("page", "0"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.errors[*].field", contains("sort", "page")));
	}

}
