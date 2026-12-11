package com.coolbookingsystem.cbsapiservice.discovery;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * Public, read-only event discovery. Visibility is read from the database on every
 * request and responses are not cached (TR-14).
 */
@RestController
@RequestMapping("/api")
class DiscoveryController {

	static final int PAGE_SIZE = 12;

	static final int FEATURED_LIMIT = 5;

	static final int RECENT_LIMIT = 4;

	static final int RELATED_LIMIT = 3;

	private final EventSearchRepository events;

	private final Clock clock;

	DiscoveryController(EventSearchRepository events, Clock clock) {
		this.events = events;
		this.clock = clock;
	}

	/** The catalogue: discoverable events matching every given filter. */
	@GetMapping("/events")
	SearchResponse search(@RequestParam(name = "q", required = false) String q,
			@RequestParam(name = "category", required = false) List<String> category,
			@RequestParam(name = "region", required = false) List<String> region,
			@RequestParam(name = "from", required = false) String from,
			@RequestParam(name = "to", required = false) String to,
			@RequestParam(name = "sort", required = false) String sort,
			@RequestParam(name = "page", required = false) String page) {
		SearchCriteria criteria = SearchCriteria.parse(q, category, region, from, to, sort, page);
		Instant now = clock.instant();
		return new SearchResponse(events.search(criteria, PAGE_SIZE, now), criteria.page(), PAGE_SIZE,
				events.count(criteria, now));
	}

	@GetMapping("/events/{slug}")
	EventDetail details(@PathVariable("slug") String slug) {
		return visibleEvent(slug, clock.instant());
	}

	@GetMapping("/events/{slug}/related")
	List<EventSummary> related(@PathVariable("slug") String slug) {
		Instant now = clock.instant();
		EventDetail event = visibleEvent(slug, now);
		return events.related(event.slug(), event.category().key(), RELATED_LIMIT, now);
	}

	@GetMapping("/collections/featured")
	List<EventSummary> featured() {
		return events.featured(FEATURED_LIMIT, clock.instant());
	}

	@GetMapping("/collections/recent")
	List<EventSummary> recent() {
		return events.recentlyPublished(RECENT_LIMIT, clock.instant());
	}

	// Unknown, draft and hidden slugs all end here, so they can't be told apart
	// (FR-DET-07).
	private EventDetail visibleEvent(String slug, Instant now) {
		return events.findVisibleBySlug(slug, now)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found."));
	}

	record SearchResponse(List<EventSummary> items, int page, int pageSize, long total) {
	}

}
