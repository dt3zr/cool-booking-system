package com.coolbookingsystem.cbsapiservice.discovery;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;

import org.junit.jupiter.api.Test;

class DemoDataSeederTests extends AbstractDiscoveryTest {

	private long count(String condition) {
		return jdbc.sql("SELECT count(*) FROM event e WHERE " + condition)
			.param("now", NOW.atOffset(ZoneOffset.UTC))
			.query(Long.class)
			.single();
	}

	private OffsetDateTime startOf(String slug) {
		return jdbc.sql("SELECT start_at FROM event WHERE slug = :slug")
			.param("slug", slug)
			.query(OffsetDateTime.class)
			.single();
	}

	@Test
	void seedsEveryKindOfEvent() {
		new DemoDataSeeder(jdbc, clock).run(null);

		assertThat(count("true")).isGreaterThanOrEqualTo(20);
		assertThat(count(PublicVisibility.DISCOVERABLE + " AND e.start_at <= :now")).isPositive();
		assertThat(count(PublicVisibility.DISCOVERABLE + " AND e.start_at > :now")).isGreaterThan(12);
		assertThat(count(PublicVisibility.VISIBLE + " AND e.end_at <= :now")).isPositive();
		assertThat(count("e.status = 'DRAFT'")).isPositive();
		assertThat(count("e.operator_hidden_at IS NOT NULL")).isPositive();
		assertThat(count("e.suspension_hidden")).isPositive();
	}

	@Test
	void canRunAgainWithoutDuplicatingAndMovesTheSchedule() {
		DemoDataSeeder seeder = new DemoDataSeeder(jdbc, clock);
		seeder.run(null);
		long total = count("true");
		OffsetDateTime start = startOf("marina-jazz-nights");

		setNow(NOW.plus(30, ChronoUnit.DAYS));
		seeder.run(null);

		assertThat(count("true")).isEqualTo(total);
		assertThat(startOf("marina-jazz-nights")).isEqualTo(start.plusDays(30));
	}

	@Test
	void leavesOtherAccountsEventsAlone() {
		event("mine").title("Marina Jazz Nights").between("2027-06-01T10:00", "2027-06-01T12:00").save();

		new DemoDataSeeder(jdbc, clock).run(null);

		assertThat(startOf("mine").toInstant()).isEqualTo(at("2027-06-01T10:00"));
	}

}
