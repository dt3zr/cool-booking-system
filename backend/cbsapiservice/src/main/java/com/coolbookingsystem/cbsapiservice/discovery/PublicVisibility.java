package com.coolbookingsystem.cbsapiservice.discovery;

/**
 * The single definition of what the public may see (TR-14), as SQL conditions on
 * the {@code event} table aliased {@code e}.
 */
final class PublicVisibility {

	/**
	 * Published and not hidden for either cause. Such an event has a public details
	 * page, even after it has ended (BR-10, BR-16).
	 */
	static final String VISIBLE = "(e.status = 'PUBLISHED' AND e.operator_hidden_at IS NULL AND NOT e.suspension_hidden)";

	/**
	 * Visible and not yet ended, so listed in the catalogue and collections
	 * (BR-09). Needs the {@code :now} parameter.
	 */
	static final String DISCOVERABLE = "(" + VISIBLE + " AND e.end_at > :now)";

	private PublicVisibility() {
	}

}
