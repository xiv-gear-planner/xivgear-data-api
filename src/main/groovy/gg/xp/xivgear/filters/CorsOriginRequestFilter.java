package gg.xp.xivgear.filters;

import io.micronaut.context.annotation.Context;
import io.micronaut.core.async.publisher.Publishers;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.MutableHttpResponse;
import io.micronaut.http.annotation.Filter;
import io.micronaut.http.filter.HttpServerFilter;
import io.micronaut.http.filter.ServerFilterChain;
import io.micronaut.http.filter.ServerFilterPhase;
import io.micronaut.http.server.HttpServerConfiguration;
import io.micronaut.http.server.cors.CorsOriginConfiguration;
import org.jspecify.annotations.NonNull;
import org.reactivestreams.Publisher;

import java.util.regex.Pattern;

/**
 * The cache-friendly response filter sets Access-Control-Allow-Origin to "*".
 * Keep the configured CORS origin allowlist effective by rejecting disallowed
 * Origin headers before they reach application endpoints.
 */
@Filter("/**")
@Context
final class CorsOriginRequestFilter implements HttpServerFilter {

	private final HttpServerConfiguration.CorsConfiguration corsConfiguration;

	CorsOriginRequestFilter(HttpServerConfiguration.CorsConfiguration corsConfiguration) {
		this.corsConfiguration = corsConfiguration;
	}

	@Override
	public @NonNull Publisher<MutableHttpResponse<?>> doFilter(HttpRequest<?> request, @NonNull ServerFilterChain chain) {
		var origin = request.getOrigin();
		if (origin.isPresent() && corsConfiguration.isEnabled()
		    && corsConfiguration.getConfigurations().values().stream()
		    .noneMatch(configuration -> matches(configuration, origin.get()))) {
			return Publishers.just(HttpResponse.status(HttpStatus.FORBIDDEN));
		}
		return chain.proceed(request);
	}

	private static boolean matches(CorsOriginConfiguration configuration, String origin) {
		if (configuration.getAllowedOrigins().contains("*") || configuration.getAllowedOrigins().contains(origin)) {
			return true;
		}
		return configuration.getAllowedOriginsRegex()
			.map(regex -> Pattern.compile(regex).matcher(origin).matches())
			.orElse(false);
	}

	@Override
	public int getOrder() {
		return ServerFilterPhase.FIRST.order();
	}
}
