package com.coolbookingsystem.cbsapiservice.discovery;

import java.time.Instant;

import com.coolbookingsystem.cbsapiservice.discovery.EventSummary.CategoryRef;

/**
 * The public fields of the details page (FR-DET-03, DR-08). The organiser email
 * is null unless its public display was acknowledged (FR-DET-05).
 */
record EventDetail(String slug, String title, CategoryRef category, String summary, String descriptionHtml,
		Instant startAt, Instant endAt, String venueName, String venueAddress, Region region, String organiserName,
		String organiserEmail, String admissionInfo, String accessibilityInfo, TemporalStatus temporalStatus) {
}
