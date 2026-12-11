package com.coolbookingsystem.cbsapiservice.discovery;

import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import com.coolbookingsystem.cbsapiservice.AbstractIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

/** A controlled "now" and event fixtures. Each test's rows are rolled back. */
@Transactional
abstract class AbstractDiscoveryTest extends AbstractIntegrationTest {

	/** Noon in Singapore on 1 January 2027. */
	static final Instant NOW = at("2027-01-01T12:00");

	@MockitoBean
	protected Clock clock;

	@Autowired
	protected JdbcClient jdbc;

	private long ownerId;

	private int sequence;

	@BeforeEach
	void startClockAndCreateOwner() {
		setNow(NOW);
		ownerId = jdbc.sql("""
				INSERT INTO user_account (email, display_name) VALUES ('owner@example.com', 'Owner')
				RETURNING id""").query(Long.class).single();
	}

	protected void setNow(Instant now) {
		when(clock.instant()).thenReturn(now);
	}

	/** A Singapore wall-clock time, such as {@code 2027-01-10T19:30}. */
	protected static Instant at(String singaporeTime) {
		return OffsetDateTime.parse(singaporeTime + ":00+08:00").toInstant();
	}

	/** A published, upcoming concert in the Central region unless changed. */
	protected EventFixture event(String slug) {
		return new EventFixture(slug);
	}

	protected final class EventFixture {

		private final String slug;

		private String title;

		private String category = "concert";

		private String region = "CENTRAL";

		private String summary = "Summary";

		private String description = "Description";

		private String venueName = "Venue";

		private String venueAddress = "Address";

		private String organiserName = "Organiser";

		private String organiserEmail;

		private boolean emailPublic;

		private String admission;

		private String accessibility;

		private Instant start = at("2027-02-01T19:00");

		private Instant end = at("2027-02-01T22:00");

		// Later fixtures are published later.
		private Instant firstPublished = at("2026-12-01T00:00").plusSeconds(60L * ++sequence);

		private boolean draft;

		private boolean operatorHidden;

		private boolean suspensionHidden;

		private EventFixture(String slug) {
			this.slug = slug;
			this.title = slug;
		}

		EventFixture title(String value) {
			title = value;
			return this;
		}

		EventFixture category(String key) {
			category = key;
			return this;
		}

		EventFixture region(String value) {
			region = value;
			return this;
		}

		EventFixture summary(String value) {
			summary = value;
			return this;
		}

		EventFixture description(String value) {
			description = value;
			return this;
		}

		EventFixture venue(String name, String address) {
			venueName = name;
			venueAddress = address;
			return this;
		}

		EventFixture organiser(String name) {
			organiserName = name;
			return this;
		}

		EventFixture contact(String email, boolean shownPublicly) {
			organiserEmail = email;
			emailPublic = shownPublicly;
			return this;
		}

		EventFixture information(String admissionInfo, String accessibilityInfo) {
			admission = admissionInfo;
			accessibility = accessibilityInfo;
			return this;
		}

		/** Singapore wall-clock times. */
		EventFixture between(String startTime, String endTime) {
			start = at(startTime);
			end = at(endTime);
			return this;
		}

		EventFixture publishedAt(String singaporeTime) {
			firstPublished = at(singaporeTime);
			return this;
		}

		EventFixture draft() {
			draft = true;
			return this;
		}

		EventFixture operatorHidden() {
			operatorHidden = true;
			return this;
		}

		EventFixture suspensionHidden() {
			suspensionHidden = true;
			return this;
		}

		long save() {
			OffsetDateTime published = firstPublished.atOffset(ZoneOffset.UTC);
			return jdbc.sql("""
					INSERT INTO event (owner_id, category_id, slug, status, title, summary, description_html,
					    description_text, start_at, end_at, venue_name, venue_address, region, organiser_name,
					    organiser_email, organiser_email_public, admission_info, accessibility_info,
					    operator_hidden_at, suspension_hidden,
					    publish_acknowledged_at, first_published_at, last_published_at)
					VALUES (:owner, (SELECT id FROM category WHERE key = :category), :slug, :status, :title,
					    :summary, :html, :text, :start, :end, :venueName, :venueAddress, :region, :organiser,
					    :email, :emailPublic, :admission, :accessibility, :hiddenAt, :suspensionHidden,
					    :published, :published, :published)
					RETURNING id""")
				.param("owner", ownerId)
				.param("category", category)
				.param("slug", slug)
				.param("status", draft ? "DRAFT" : "PUBLISHED")
				.param("title", title)
				.param("summary", summary)
				.param("html", "<p>" + description + "</p>")
				.param("text", description)
				.param("start", start.atOffset(ZoneOffset.UTC))
				.param("end", end.atOffset(ZoneOffset.UTC))
				.param("venueName", venueName)
				.param("venueAddress", venueAddress)
				.param("region", region)
				.param("organiser", organiserName)
				.param("email", organiserEmail)
				.param("emailPublic", emailPublic)
				.param("admission", admission)
				.param("accessibility", accessibility)
				.param("hiddenAt", operatorHidden ? published : null)
				.param("suspensionHidden", suspensionHidden)
				.param("published", published)
				.query(Long.class)
				.single();
		}

	}

}
