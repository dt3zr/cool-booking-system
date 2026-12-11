package com.coolbookingsystem.cbsapiservice.discovery;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.coolbookingsystem.cbsapiservice.discovery.EventSummary.CategoryRef;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/**
 * Read-only queries behind public discovery (TR-13). Every query applies
 * {@link PublicVisibility}, and every ordering ends with the event ID so that it
 * is deterministic.
 */
@Repository
class EventSearchRepository {

	static final ZoneId SINGAPORE = ZoneId.of("Asia/Singapore");

	private static final String FROM = " FROM event e JOIN category c ON c.id = e.category_id";

	private static final String SUMMARY_COLUMNS = """
			SELECT e.slug, e.title, c.key AS category_key, c.label AS category_label, e.summary,
			       e.start_at, e.end_at, e.venue_name, e.region""";

	/** The fields searched by keyword (FR-CAT-02). */
	private static final String KEYWORD_MATCH = Stream
		.of("e.title", "e.summary", "e.description_text", "c.label", "e.venue_name", "e.venue_address",
				"e.organiser_name")
		.map(column -> column + " ILIKE :keyword")
		.collect(Collectors.joining(" OR ", "(", ")"));

	private final JdbcClient jdbc;

	EventSearchRepository(JdbcClient jdbc) {
		this.jdbc = jdbc;
	}

	/** Filter groups combine with AND; values within a group with OR (FR-CAT-06). */
	List<EventSummary> search(SearchCriteria criteria, int pageSize, Instant now) {
		Map<String, Object> params = new HashMap<>();
		String where = where(criteria, now, params);
		String order = switch (criteria.sort()) {
			// Ongoing events started earliest, so they come first (FR-CAT-09).
			case DATE -> "e.start_at, e.id";
			case RECENT -> "e.first_published_at DESC, e.id";
		};
		params.put("limit", pageSize);
		params.put("offset", (criteria.page() - 1L) * pageSize);
		return summaries(where + " ORDER BY " + order + " LIMIT :limit OFFSET :offset", params, now);
	}

	long count(SearchCriteria criteria, Instant now) {
		Map<String, Object> params = new HashMap<>();
		String where = where(criteria, now, params);
		return jdbc.sql("SELECT count(*)" + FROM + where).params(params).query(Long.class).single();
	}

	/** BR-20: ongoing events by soonest end, then upcoming events by soonest start. */
	List<EventSummary> featured(int limit, Instant now) {
		return summaries(" WHERE " + PublicVisibility.DISCOVERABLE + """
				 ORDER BY e.start_at > :now,
				          CASE WHEN e.start_at > :now THEN e.start_at ELSE e.end_at END,
				          e.id
				 LIMIT :limit""", Map.of("now", timestamp(now), "limit", limit), now);
	}

	/** Newest first publication (BR-18). */
	List<EventSummary> recentlyPublished(int limit, Instant now) {
		return summaries(
				" WHERE " + PublicVisibility.DISCOVERABLE + " ORDER BY e.first_published_at DESC, e.id LIMIT :limit",
				Map.of("now", timestamp(now), "limit", limit), now);
	}

	/** Other discoverable events in the same category (FR-DET-10). */
	List<EventSummary> related(String slug, String categoryKey, int limit, Instant now) {
		return summaries(
				" WHERE " + PublicVisibility.DISCOVERABLE
						+ " AND c.key = :category AND e.slug <> :slug ORDER BY e.start_at, e.id LIMIT :limit",
				Map.of("now", timestamp(now), "category", categoryKey, "slug", slug, "limit", limit), now);
	}

	/** A publicly visible event, ended or not. Empty for every other slug. */
	Optional<EventDetail> findVisibleBySlug(String slug, Instant now) {
		return jdbc.sql(SUMMARY_COLUMNS + """
				, e.description_html, e.venue_address, e.organiser_name,
				CASE WHEN e.organiser_email_public THEN e.organiser_email END AS public_email,
				e.admission_info, e.accessibility_info""" + FROM + " WHERE e.slug = :slug AND "
				+ PublicVisibility.VISIBLE)
			.param("slug", slug)
			.query((rs, rowNum) -> {
				EventSummary event = summary(rs, now);
				return new EventDetail(event.slug(), event.title(), event.category(), event.summary(),
						rs.getString("description_html"), event.startAt(), event.endAt(), event.venueName(),
						rs.getString("venue_address"), event.region(), rs.getString("organiser_name"),
						rs.getString("public_email"), rs.getString("admission_info"),
						rs.getString("accessibility_info"), event.temporalStatus());
			})
			.optional();
	}

	private static String where(SearchCriteria criteria, Instant now, Map<String, Object> params) {
		List<String> conditions = new ArrayList<>();
		conditions.add(PublicVisibility.DISCOVERABLE);
		params.put("now", timestamp(now));

		if (criteria.keyword() != null) {
			conditions.add(KEYWORD_MATCH);
			params.put("keyword", "%" + escapeLike(criteria.keyword()) + "%");
		}
		if (!criteria.categories().isEmpty()) {
			conditions.add("c.key IN (:categories)");
			params.put("categories", criteria.categories());
		}
		if (!criteria.regions().isEmpty()) {
			conditions.add("e.region IN (:regions)");
			params.put("regions", criteria.regions().stream().map(Region::name).toList());
		}
		// The selected dates are the half-open interval [from 00:00, to + 1 day 00:00)
		// in Singapore, and an event matches if [start, end) overlaps it (BR-15).
		if (criteria.from() != null) {
			conditions.add("e.end_at > :rangeStart");
			params.put("rangeStart", startOfDay(criteria.from()));
		}
		if (criteria.to() != null) {
			conditions.add("e.start_at < :rangeEnd");
			params.put("rangeEnd", startOfDay(criteria.to().plusDays(1)));
		}
		return " WHERE " + String.join(" AND ", conditions);
	}

	private List<EventSummary> summaries(String clauses, Map<String, Object> params, Instant now) {
		return jdbc.sql(SUMMARY_COLUMNS + FROM + clauses)
			.params(params)
			.query((rs, rowNum) -> summary(rs, now))
			.list();
	}

	private static EventSummary summary(ResultSet rs, Instant now) throws SQLException {
		Instant start = rs.getObject("start_at", OffsetDateTime.class).toInstant();
		Instant end = rs.getObject("end_at", OffsetDateTime.class).toInstant();
		return new EventSummary(rs.getString("slug"), rs.getString("title"),
				new CategoryRef(rs.getString("category_key"), rs.getString("category_label")), rs.getString("summary"),
				start, end, rs.getString("venue_name"), Region.valueOf(rs.getString("region")),
				TemporalStatus.of(start, end, now));
	}

	/** Makes the keyword match literally, using LIKE's default escape character. */
	private static String escapeLike(String text) {
		return text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
	}

	private static OffsetDateTime startOfDay(LocalDate date) {
		return date.atStartOfDay(SINGAPORE).toOffsetDateTime();
	}

	// The PostgreSQL driver accepts OffsetDateTime but not Instant.
	private static OffsetDateTime timestamp(Instant instant) {
		return instant.atOffset(ZoneOffset.UTC);
	}

}
