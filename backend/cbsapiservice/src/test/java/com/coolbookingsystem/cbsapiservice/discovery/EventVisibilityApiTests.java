package com.coolbookingsystem.cbsapiservice.discovery;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Details, collections and the visibility rules (TR-14, AC-01, AC-02, AC-15). */
class EventVisibilityApiTests extends AbstractDiscoveryTest {

	@Test
	void returnsThePublicDetails() throws Exception {
		event("show").title("The Show")
			.summary("Short")
			.description("Long")
			.venue("Hall", "1 Road")
			.organiser("Org")
			.contact("hello@example.com", true)
			.information("Ages 13 and above", "Step-free")
			.save();

		mockMvc.perform(get("/api/events/show"))
			.andExpect(status().isOk())
			.andExpect(header().string("Cache-Control", containsString("no-store")))
			.andExpect(jsonPath("$.title").value("The Show"))
			.andExpect(jsonPath("$.category.label").value("Concert"))
			.andExpect(jsonPath("$.summary").value("Short"))
			.andExpect(jsonPath("$.descriptionHtml").value("<p>Long</p>"))
			.andExpect(jsonPath("$.startAt").value("2027-02-01T11:00:00Z"))
			.andExpect(jsonPath("$.endAt").value("2027-02-01T14:00:00Z"))
			.andExpect(jsonPath("$.venueName").value("Hall"))
			.andExpect(jsonPath("$.venueAddress").value("1 Road"))
			.andExpect(jsonPath("$.region").value("CENTRAL"))
			.andExpect(jsonPath("$.organiserName").value("Org"))
			.andExpect(jsonPath("$.organiserEmail").value("hello@example.com"))
			.andExpect(jsonPath("$.admissionInfo").value("Ages 13 and above"))
			.andExpect(jsonPath("$.accessibilityInfo").value("Step-free"))
			.andExpect(jsonPath("$.temporalStatus").value("UPCOMING"))
			// DR-08: nothing about the owner or moderation.
			.andExpect(jsonPath("$.id").doesNotExist())
			.andExpect(jsonPath("$.ownerId").doesNotExist())
			.andExpect(jsonPath("$.status").doesNotExist());
	}

	// FR-DET-05
	@Test
	void withholdsAnUnacknowledgedContactEmail() throws Exception {
		event("show").contact("private@example.com", false).save();

		mockMvc.perform(get("/api/events/show"))
			.andExpect(jsonPath("$.organiserEmail", nullValue()))
			.andExpect(content().string(not(containsString("private@example.com"))));
	}

	// FR-DET-07
	@Test
	void givesTheSameNotFoundResponseForUnknownDraftAndHiddenEvents() throws Exception {
		event("draft").draft().save();
		event("operator-hidden").operatorHidden().save();
		event("suspension-hidden").suspensionHidden().save();

		String unknown = notFoundBody("unknown");

		for (String slug : new String[] { "draft", "operator-hidden", "suspension-hidden" }) {
			assertThat(notFoundBody(slug)).isEqualTo(unknown);
		}
	}

	// The body apart from "instance", which only echoes the requested path.
	private String notFoundBody(String slug) throws Exception {
		mockMvc.perform(get("/api/events/" + slug + "/related")).andExpect(status().isNotFound());
		return mockMvc.perform(get("/api/events/" + slug))
			.andExpect(status().isNotFound())
			.andReturn()
			.getResponse()
			.getContentAsString()
			.replace("/api/events/" + slug, "");
	}

	// BR-09, FR-HOME-09, FR-CAT-13
	@ParameterizedTest
	@ValueSource(strings = { "/api/collections/featured", "/api/collections/recent",
			"/api/events/shown/related" })
	void leavesDraftHiddenAndEndedEventsOutOfCollections(String path) throws Exception {
		event("shown").save();
		event("also-shown").save();
		event("draft").draft().save();
		event("operator-hidden").operatorHidden().save();
		event("suspension-hidden").suspensionHidden().save();
		event("ended").between("2026-12-01T10:00", "2026-12-01T12:00").save();

		mockMvc.perform(get(path))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[?(@.slug != 'shown' && @.slug != 'also-shown')]", empty()))
			.andExpect(jsonPath("$[?(@.slug == 'also-shown')].slug", contains("also-shown")));
	}

	@Test
	void leavesDraftHiddenAndEndedEventsOutOfTheCatalogue() throws Exception {
		event("shown").save();
		event("draft").draft().save();
		event("operator-hidden").operatorHidden().save();
		event("suspension-hidden").suspensionHidden().save();
		event("ended").between("2026-12-01T10:00", "2026-12-01T12:00").save();

		mockMvc.perform(get("/api/events"))
			.andExpect(jsonPath("$.total").value(1))
			.andExpect(jsonPath("$.items[*].slug", contains("shown")));
	}

	// AC-15, BR-10: the end instant passes.
	@Test
	void anEventThatEndsLeavesDiscoveryButKeepsItsPage() throws Exception {
		event("show").between("2027-01-01T11:00", "2027-01-01T13:00").save();

		mockMvc.perform(get("/api/events/show")).andExpect(jsonPath("$.temporalStatus").value("ONGOING"));
		mockMvc.perform(get("/api/events")).andExpect(jsonPath("$.total").value(1));
		mockMvc.perform(get("/api/collections/featured")).andExpect(jsonPath("$[0].slug").value("show"));

		setNow(at("2027-01-01T13:00"));

		mockMvc.perform(get("/api/events/show"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.temporalStatus").value("ENDED"));
		mockMvc.perform(get("/api/events")).andExpect(jsonPath("$.total").value(0));
		mockMvc.perform(get("/api/collections/featured")).andExpect(jsonPath("$", empty()));
		mockMvc.perform(get("/api/collections/recent")).andExpect(jsonPath("$", empty()));
	}

	@Test
	void isOngoingFromTheStartInstant() throws Exception {
		event("show").between("2027-01-01T12:00", "2027-01-01T13:00").save();

		mockMvc.perform(get("/api/events/show")).andExpect(jsonPath("$.temporalStatus").value("ONGOING"));
	}

	// BR-20
	@Test
	void featuresOngoingEventsBySoonestEndThenUpcomingBySoonestStart() throws Exception {
		event("upcoming-second").between("2027-03-01T10:00", "2027-03-01T12:00").save();
		event("ongoing-ends-later").between("2026-12-01T10:00", "2027-01-20T12:00").save();
		event("upcoming-first").between("2027-02-01T10:00", "2027-02-01T12:00").save();
		event("ongoing-ends-sooner").between("2026-12-20T10:00", "2027-01-05T12:00").save();
		event("upcoming-first-tie").between("2027-02-01T10:00", "2027-02-01T11:00").save();
		event("beyond-the-limit").between("2027-04-01T10:00", "2027-04-01T12:00").save();

		mockMvc.perform(get("/api/collections/featured"))
			.andExpect(jsonPath("$[*].slug", contains("ongoing-ends-sooner", "ongoing-ends-later", "upcoming-first",
					"upcoming-first-tie", "upcoming-second")));
	}

	@Test
	void listsTheFourMostRecentlyPublished() throws Exception {
		for (int day = 1; day <= 5; day++) {
			event("day-" + day).publishedAt("2026-12-0" + day + "T10:00").save();
		}

		mockMvc.perform(get("/api/collections/recent"))
			.andExpect(jsonPath("$[*].slug", contains("day-5", "day-4", "day-3", "day-2")));
	}

	// FR-DET-10
	@Test
	void relatesUpToThreeOtherEventsInTheSameCategory() throws Exception {
		event("current").save();
		event("fourth").between("2027-05-01T10:00", "2027-05-01T12:00").save();
		event("first").between("2027-02-01T10:00", "2027-02-01T12:00").save();
		event("third").between("2027-04-01T10:00", "2027-04-01T12:00").save();
		event("second").between("2027-03-01T10:00", "2027-03-01T12:00").save();
		event("other-category").category("comedy").save();

		mockMvc.perform(get("/api/events/current/related"))
			.andExpect(jsonPath("$[*].slug", contains("first", "second", "third")));
	}

}
