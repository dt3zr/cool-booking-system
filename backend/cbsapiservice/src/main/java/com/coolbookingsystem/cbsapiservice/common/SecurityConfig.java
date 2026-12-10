package com.coolbookingsystem.cbsapiservice.common;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

@Configuration(proxyBeanMethods = false)
class SecurityConfig {

	/**
	 * Temporary M0 chain: permits every request and has no CSRF protection, which
	 * is acceptable only while the API is read-only. M2 replaces it with the user
	 * filter chain and cookie-based CSRF protection.
	 */
	@Bean
	SecurityFilterChain temporaryPermitAllFilterChain(HttpSecurity http) {
		return http
			.authorizeHttpRequests(requests -> requests.anyRequest().permitAll())
			.csrf(AbstractHttpConfigurer::disable)
			.build();
	}

}
