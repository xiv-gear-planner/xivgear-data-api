package gg.xp.xivgear.dataapi.serialization;

import io.micronaut.context.annotation.Context;
import io.micronaut.context.annotation.Factory;
import io.micronaut.context.annotation.Primary;
import io.micronaut.context.annotation.Replaces;
import io.micronaut.jackson.databind.JacksonDatabindMapper;
import io.micronaut.json.JsonMapper;
import jakarta.inject.Singleton;

/**
 * Replaces the default Micronaut JsonMapper with Jackson databind.
 */
@Factory
@Context
public class JacksonExtras {
	@Singleton
	@Primary
	@Replaces(JsonMapper.class)
	public JsonMapper jsonMapper(JacksonDatabindMapper mapper) {
		return mapper;
	}

}
