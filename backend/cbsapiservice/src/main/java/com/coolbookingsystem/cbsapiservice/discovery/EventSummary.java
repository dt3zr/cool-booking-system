package com.coolbookingsystem.cbsapiservice.discovery;

import java.time.Instant;

/** The public fields shown on an event card (FR-CARD-02, DR-08). */
record EventSummary(String slug, String title, CategoryRef category, String summary, Instant startAt, Instant endAt,
		String venueName, Region region, TemporalStatus temporalStatus) {

	record CategoryRef(String key, String label) {
	}

}
