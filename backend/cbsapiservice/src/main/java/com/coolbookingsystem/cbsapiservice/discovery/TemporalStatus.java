package com.coolbookingsystem.cbsapiservice.discovery;

import java.time.Instant;

/** Derived from the event interval and the current instant (SRS §7.2). */
enum TemporalStatus {

	UPCOMING, ONGOING, ENDED;

	static TemporalStatus of(Instant start, Instant end, Instant now) {
		if (now.isBefore(start)) {
			return UPCOMING;
		}
		return now.isBefore(end) ? ONGOING : ENDED;
	}

}
