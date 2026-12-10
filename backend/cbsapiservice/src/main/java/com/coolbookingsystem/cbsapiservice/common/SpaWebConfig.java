package com.coolbookingsystem.cbsapiservice.common;

import java.io.IOException;
import java.time.Duration;

import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

/**
 * Single-origin delivery of the SPA (TR-22). Existing files are served as they
 * are, other browser routes receive {@code index.html}, and unknown API paths and
 * missing files keep their 404.
 */
@Configuration(proxyBeanMethods = false)
class SpaWebConfig implements WebMvcConfigurer {

	private static final String STATIC_LOCATION = "classpath:/static/";

	@Override
	public void addViewControllers(ViewControllerRegistry registry) {
		registry.addViewController("/").setViewName("forward:/index.html");
	}

	@Override
	public void addResourceHandlers(ResourceHandlerRegistry registry) {
		// Vite puts a content hash in these file names.
		registry.addResourceHandler("/assets/**")
			.addResourceLocations(STATIC_LOCATION + "assets/")
			.setCacheControl(CacheControl.maxAge(Duration.ofDays(365)).cachePublic().immutable());

		registry.addResourceHandler("/**")
			.addResourceLocations(STATIC_LOCATION)
			.setCacheControl(CacheControl.noCache())
			.resourceChain(false)
			.addResolver(new SpaFallbackResolver());
	}

	private static final class SpaFallbackResolver extends PathResourceResolver {

		@Override
		protected Resource getResource(String resourcePath, Resource location) throws IOException {
			Resource requested = super.getResource(resourcePath, location);
			if (requested != null || !isBrowserRoute(resourcePath)) {
				return requested;
			}
			return super.getResource("index.html", location);
		}

		private static boolean isBrowserRoute(String path) {
			if (path.equals("api") || path.startsWith("api/") || path.startsWith("assets/")) {
				return false;
			}
			// Slugs and IDs never contain dots, so a dot means a file was requested.
			return path.substring(path.lastIndexOf('/') + 1).indexOf('.') < 0;
		}

	}

}
