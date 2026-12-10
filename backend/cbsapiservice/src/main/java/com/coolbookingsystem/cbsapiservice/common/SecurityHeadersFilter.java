package com.coolbookingsystem.cbsapiservice.common;

import java.io.IOException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Security headers for every response (TR-04). Runs ahead of Spring Security so
 * that rejected requests carry them too.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
class SecurityHeadersFilter extends OncePerRequestFilter {

	private static final String TURNSTILE = "https://challenges.cloudflare.com";

	static final String CONTENT_SECURITY_POLICY = String.join("; ",
			"default-src 'self'",
			"script-src 'self' " + TURNSTILE,
			"frame-src " + TURNSTILE,
			"style-src 'self'",
			"img-src 'self' data: blob:",
			"object-src 'none'",
			"base-uri 'self'",
			"form-action 'self'",
			"frame-ancestors 'none'");

	// Swagger UI applies inline styles. Relaxed for its own pages only.
	private static final String SWAGGER_UI_PATH = "/api/docs/swagger-ui/";

	private static final String SWAGGER_UI_CONTENT_SECURITY_POLICY = CONTENT_SECURITY_POLICY
		.replace("style-src 'self'", "style-src 'self' 'unsafe-inline'");

	static final String REFERRER_POLICY = "strict-origin-when-cross-origin";

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		boolean swaggerUi = request.getRequestURI().startsWith(request.getContextPath() + SWAGGER_UI_PATH);
		response.setHeader("Content-Security-Policy",
				swaggerUi ? SWAGGER_UI_CONTENT_SECURITY_POLICY : CONTENT_SECURITY_POLICY);
		response.setHeader("X-Content-Type-Options", "nosniff");
		response.setHeader("Referrer-Policy", REFERRER_POLICY);
		filterChain.doFilter(request, response);
	}

}
