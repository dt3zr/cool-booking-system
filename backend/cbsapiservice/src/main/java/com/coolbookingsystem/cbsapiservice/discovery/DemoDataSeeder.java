package com.coolbookingsystem.cbsapiservice.discovery;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Demo events for local development and end-to-end tests. Safe to run on every
 * start-up: an event is matched by its title under the demo account, and only its
 * schedule is moved so that it stays relative to today. Nothing is deleted, and
 * events owned by other accounts are never touched.
 */
@Component
@Profile("local")
class DemoDataSeeder implements ApplicationRunner {

	static final String OWNER_EMAIL = "demo-organiser@example.com";

	private final JdbcClient jdbc;

	private final Clock clock;

	DemoDataSeeder(JdbcClient jdbc, Clock clock) {
		this.jdbc = jdbc;
		this.clock = clock;
	}

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		long ownerId = demoOwner();
		Instant now = clock.instant();
		LocalDate today = LocalDate.ofInstant(now, EventSearchRepository.SINGAPORE);
		for (DemoEvent event : EVENTS) {
			OffsetDateTime start = at(today.plusDays(event.startDay), event.startTime);
			OffsetDateTime end = at(today.plusDays(event.endDay), event.endTime);
			int updated = jdbc.sql("""
					UPDATE event SET start_at = :start, end_at = :end, updated_at = :now
					WHERE owner_id = :owner AND title = :title""")
				.param("start", start)
				.param("end", end)
				.param("now", now.atOffset(ZoneOffset.UTC))
				.param("owner", ownerId)
				.param("title", event.title)
				.update();
			if (updated == 0) {
				insert(event, ownerId, start, end, now);
			}
		}
	}

	private long demoOwner() {
		jdbc.sql("""
				INSERT INTO user_account (email, display_name) VALUES (:email, 'Demo Organiser')
				ON CONFLICT (email) DO NOTHING""").param("email", OWNER_EMAIL).update();
		return jdbc.sql("SELECT id FROM user_account WHERE email = :email")
			.param("email", OWNER_EMAIL)
			.query(Long.class)
			.single();
	}

	private void insert(DemoEvent event, long ownerId, OffsetDateTime start, OffsetDateTime end, Instant now) {
		boolean published = event.state != State.DRAFT;
		OffsetDateTime publishedAt = published
				? now.minus(event.publishedDaysAgo, ChronoUnit.DAYS).atOffset(ZoneOffset.UTC) : null;
		jdbc.sql("""
				INSERT INTO event (owner_id, category_id, slug, status, title, summary, description_html,
				    description_text, start_at, end_at, venue_name, venue_address, region, organiser_name,
				    organiser_email, organiser_email_public, admission_info, accessibility_info,
				    operator_hidden_at, operator_hide_reason, suspension_hidden,
				    publish_acknowledged_at, first_published_at, last_published_at)
				VALUES (:owner, (SELECT id FROM category WHERE key = :category), :slug, :status, :title, :summary,
				    :descriptionHtml, :descriptionText, :start, :end, :venueName, :venueAddress, :region,
				    :organiserName, :organiserEmail, :emailPublic, :admission, :accessibility,
				    :hiddenAt, :hideReason, :suspensionHidden, :publishedAt, :publishedAt, :publishedAt)
				ON CONFLICT (slug) DO NOTHING""")
			.param("owner", ownerId)
			.param("category", event.category)
			.param("slug", published ? event.slug : null)
			.param("status", published ? "PUBLISHED" : "DRAFT")
			.param("title", event.title)
			.param("summary", event.summary)
			.param("descriptionHtml", "<p>" + event.summary + "</p><h2>What to expect</h2><p>" + event.detail + "</p>")
			.param("descriptionText", event.summary + " What to expect " + event.detail)
			.param("start", start)
			.param("end", end)
			.param("venueName", event.venue.name)
			.param("venueAddress", event.venue.address)
			.param("region", event.venue.region.name())
			.param("organiserName", event.organiser)
			.param("organiserEmail", event.contact == Contact.NONE ? null : "hello@example.com")
			.param("emailPublic", event.contact == Contact.PUBLIC)
			.param("admission", event.admission)
			.param("accessibility", event.accessibility)
			.param("hiddenAt", event.state == State.OPERATOR_HIDDEN ? now.atOffset(ZoneOffset.UTC) : null)
			.param("hideReason", event.state == State.OPERATOR_HIDDEN ? "Demo of a hidden listing" : null)
			.param("suspensionHidden", event.state == State.SUSPENSION_HIDDEN)
			.param("publishedAt", publishedAt)
			.update();
	}

	private static OffsetDateTime at(LocalDate date, String time) {
		return date.atTime(LocalTime.parse(time)).atZone(EventSearchRepository.SINGAPORE).toOffsetDateTime();
	}

	private enum State {

		PUBLISHED, DRAFT, OPERATOR_HIDDEN, SUSPENSION_HIDDEN

	}

	private enum Contact {

		NONE, PRIVATE, PUBLIC

	}

	private record Venue(String name, String address, Region region) {
	}

	/** Days are relative to today in Singapore. */
	private record DemoEvent(String slug, String title, String category, Venue venue, String organiser, int startDay,
			String startTime, int endDay, String endTime, int publishedDaysAgo, State state, Contact contact,
			String summary, String detail, String admission, String accessibility) {
	}

	private static final Venue ARTS_HOUSE = new Venue("The Arts House", "1 Old Parliament Lane, Singapore 179429",
			Region.CENTRAL);

	private static final Venue ESPLANADE = new Venue("Esplanade Concert Hall", "1 Esplanade Drive, Singapore 038981",
			Region.CENTRAL);

	private static final Venue FORT_CANNING = new Venue("Fort Canning Green", "River Valley Road, Singapore 179037",
			Region.CENTRAL);

	private static final Venue TAMPINES = new Venue("Our Tampines Hub", "1 Tampines Walk, Singapore 528523",
			Region.EAST);

	private static final Venue JURONG = new Venue("Jurong Lake Gardens", "104 Yuan Ching Road, Singapore 618665",
			Region.WEST);

	private static final Venue WOODLANDS = new Venue("Woodlands Regional Library",
			"900 South Woodlands Drive, Singapore 730900", Region.NORTH);

	private static final Venue PUNGGOL = new Venue("One Punggol", "1 Punggol Drive, Singapore 828629",
			Region.NORTH_EAST);

	private static final List<DemoEvent> EVENTS = List.of(
			// Ongoing
			new DemoEvent("jazz-month-at-the-arts-house", "Jazz Month at the Arts House", "lifestyle-leisure",
					ARTS_HOUSE, "River Quarter Arts", -6, "10:00", 12, "22:00", 20, State.PUBLISHED, Contact.PUBLIC,
					"A month of listening sessions, talks and informal jam nights.",
					"Drop in for a different programme each evening, led by local musicians.",
					"All ages welcome. Children under 12 should come with an adult.",
					"Step-free access from the main entrance. A hearing loop is available."),
			new DemoEvent("light-and-shadow-exhibition", "Light and Shadow: A Photography Exhibition",
					"art-exhibition", ARTS_HOUSE, "Aperture Collective", -10, "11:00", 4, "19:00", 14,
					State.PUBLISHED, Contact.PRIVATE, "Forty photographs of Singapore after dark.",
					"Works by twelve photographers, with guided walkthroughs on weekends.", null,
					"Wheelchair accessible. Large-print captions are at the front desk."),
			new DemoEvent("lakeside-makers-fair", "Lakeside Makers Fair", "family-entertainment", JURONG,
					"Westside Makers", -1, "09:00", 2, "18:00", 8, State.PUBLISHED, Contact.NONE,
					"Hands-on craft, robotics and gardening stations by the lake.",
					"Families can build, plant and take home what they make.", "Wear covered shoes.", null),
			// Upcoming
			new DemoEvent("sunrise-yoga-on-the-green", "Sunrise Yoga on the Green", "lifestyle-leisure",
					FORT_CANNING, "Morning Movement", 3, "07:00", 3, "08:30", 2, State.PUBLISHED, Contact.NONE,
					"A gentle outdoor session for all levels.", "Bring your own mat and a bottle of water.", null,
					null),
			new DemoEvent("comedy-open-mic-tampines", "Comedy Open Mic Night", "comedy", TAMPINES, "Laugh Lab", 5,
					"19:30", 5, "22:00", 4, State.PUBLISHED, Contact.PUBLIC,
					"New and seasoned comics try out fresh material.", "Sign-ups for performers open at the door.",
					"Recommended for ages 16 and above.", null),
			new DemoEvent("marina-jazz-nights", "Marina Jazz Nights", "concert", ESPLANADE, "Bay Sound Company", 7,
					"19:30", 7, "22:00", 5, State.PUBLISHED, Contact.PUBLIC,
					"An evening of big band standards and new local compositions.",
					"Two sets with a short interval, followed by a meet-the-band session.",
					"Latecomers are seated between pieces.", "Wheelchair seating is available in the stalls."),
			new DemoEvent("jazz-piano-workshop", "Jazz Piano Workshop", "workshops-education", ARTS_HOUSE,
					"Keys Studio", 8, "14:00", 8, "17:00", 3, State.PUBLISHED, Contact.NONE,
					"Learn voicings and comping in a small group.", "Basic piano reading is helpful.", null, null),
			new DemoEvent("jazz-brunch-on-the-lawn", "Jazz Brunch on the Lawn", "lifestyle-leisure", FORT_CANNING,
					"Green Table Society", 9, "10:30", 9, "14:00", 1, State.PUBLISHED, Contact.NONE,
					"A relaxed late morning with a live trio.", "Picnic mats are welcome on the lawn.", null, null),
			new DemoEvent("eastside-jazz-social", "Eastside Jazz Social", "concert", TAMPINES, "Eastside Players", 10,
					"18:00", 10, "21:00", 6, State.PUBLISHED, Contact.NONE,
					"Community musicians share the stage for a night of swing.",
					"Bring an instrument if you would like to sit in.", null, null),
			new DemoEvent("the-lighthouse-keeper", "The Lighthouse Keeper", "theatre", ARTS_HOUSE,
					"Second Stage Theatre", 12, "20:00", 14, "22:00", 7, State.PUBLISHED, Contact.PRIVATE,
					"A new two-hander about memory and the sea.", "Runs for ninety minutes without an interval.",
					"Recommended for ages 13 and above.", "A captioned performance is offered on the second night."),
			new DemoEvent("punggol-waterway-fun-run", "Punggol Waterway Fun Run", "sports", PUNGGOL,
					"North-East Runners", 18, "07:00", 18, "10:00", 9, State.PUBLISHED, Contact.PUBLIC,
					"A five kilometre community run along the waterway.", "Water points are placed every kilometre.",
					"Runners under 16 need a parent or guardian present.", null),
			new DemoEvent("storytime-in-woodlands", "Saturday Storytime in Woodlands", "family-entertainment",
					WOODLANDS, "Little Pages", 20, "10:00", 20, "11:00", 10, State.PUBLISHED, Contact.NONE,
					"Picture books, songs and puppets for young readers.", "Best suited to ages three to six.", null,
					"A quiet corner is available."),
			new DemoEvent("monsoon-dance-showcase", "Monsoon Dance Showcase", "dance", PUNGGOL, "Rainfall Dance",
					25, "19:00", 25, "21:00", 11, State.PUBLISHED, Contact.NONE,
					"Contemporary and traditional pieces inspired by the rains.",
					"Followed by a short conversation with the choreographers.", null, null),
			new DemoEvent("strings-at-dusk", "Strings at Dusk", "orchestra-classical", ESPLANADE,
					"Harbour Chamber Orchestra", 33, "18:30", 33, "20:30", 12, State.PUBLISHED, Contact.NONE,
					"Serenades for string orchestra.", "Includes a short pre-concert talk.", null, null),
			new DemoEvent("island-story-the-musical", "Island Story: The Musical", "musical", ESPLANADE,
					"Kampong Productions", 45, "19:30", 52, "22:00", 13, State.PUBLISHED, Contact.NONE,
					"Three generations of one family, told in song.", "Performed in English with surtitles.", null,
					null),
			new DemoEvent("year-end-jazz-gala", "Year-End Jazz Gala", "concert", ESPLANADE, "Bay Sound Company", 60,
					"19:00", 60, "23:00", 15, State.PUBLISHED, Contact.NONE,
					"The season finale with guest vocalists.", "Formal or festive dress is encouraged.", null, null),
			// Ended
			new DemoEvent("harvest-lantern-walk", "Harvest Lantern Walk", "lifestyle-leisure", JURONG,
					"Westside Makers", -30, "18:00", -30, "21:00", 50, State.PUBLISHED, Contact.NONE,
					"An evening stroll among lanterns made by residents.", "The route is about two kilometres.", null,
					null),
			new DemoEvent("spring-strings-recital", "Spring Strings Recital", "orchestra-classical", ARTS_HOUSE,
					"Harbour Chamber Orchestra", -12, "19:00", -12, "21:00", 40, State.PUBLISHED, Contact.NONE,
					"Students and mentors perform together.", "A programme of short chamber works.", null, null),
			// Never public: a draft and one example of each kind of hide
			new DemoEvent(null, "Untitled Jazz Session (draft)", "concert", ARTS_HOUSE, "River Quarter Arts", 15,
					"19:00", 15, "21:00", 0, State.DRAFT, Contact.NONE, "A draft that has not been published.",
					"Details to follow.", null, null),
			new DemoEvent("hidden-rooftop-jazz", "Rooftop Jazz (hidden by platform)", "concert", ARTS_HOUSE,
					"River Quarter Arts", 11, "19:00", 11, "21:00", 2, State.OPERATOR_HIDDEN, Contact.NONE,
					"A listing hidden by an operator.", "Not publicly visible.", null, null),
			new DemoEvent("suspended-organiser-showcase", "Showcase (organiser suspended)", "other", TAMPINES,
					"Paused Productions", 16, "19:00", 16, "21:00", 2, State.SUSPENSION_HIDDEN, Contact.NONE,
					"A listing hidden because its organiser is suspended.", "Not publicly visible.", null, null));

}
