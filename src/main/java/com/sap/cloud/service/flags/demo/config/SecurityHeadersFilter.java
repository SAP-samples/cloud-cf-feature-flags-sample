package com.sap.cloud.service.flags.demo.config;

import java.io.IOException;

import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Adds security response headers to every response (including static
 * resources and error pages).
 */
@Component
public class SecurityHeadersFilter extends OncePerRequestFilter {

	// Bootswatch (loaded from jsDelivr) imports its web font from Google Fonts.
	static final String CONTENT_SECURITY_POLICY = String.join("; ",
			"default-src 'none'",
			"script-src 'self'",
			"style-src 'self' https://cdn.jsdelivr.net https://fonts.googleapis.com",
			"font-src https://fonts.gstatic.com",
			"img-src 'self' data:",
			"connect-src 'self'",
			"form-action 'self'",
			"base-uri 'none'",
			"object-src 'none'",
			"frame-ancestors 'none'");

	static final String HSTS = "max-age=31536000; includeSubDomains";

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws ServletException, IOException {
		response.setHeader("Content-Security-Policy", CONTENT_SECURITY_POLICY);
		// Legacy equivalent of CSP frame-ancestors for older browsers.
		response.setHeader("X-Frame-Options", "DENY");
		response.setHeader("X-Content-Type-Options", "nosniff");
		response.setHeader("Referrer-Policy", "no-referrer");
		// Browsers ignore HSTS received over plain HTTP, so only send it on secure
		// requests. On Cloud Foundry, TLS is terminated by the router and Spring Boot
		// honors X-Forwarded-Proto, so isSecure() is true there.
		if (request.isSecure()) {
			response.setHeader("Strict-Transport-Security", HSTS);
		}
		chain.doFilter(request, response);
	}
}
