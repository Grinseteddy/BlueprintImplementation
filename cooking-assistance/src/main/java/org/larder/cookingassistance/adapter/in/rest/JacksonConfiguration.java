package org.larder.cookingassistance.adapter.in.rest;

import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.cfg.DateTimeFeature;

/** JSON reading of the REST API (Jackson 3, the converter Spring MVC reads bodies with). */
@Configuration
class JacksonConfiguration {

  // INV-27: an Occasion keeps the offset the Cook gave, not UTC (decided 2026-12-02)
  @Bean
  JsonMapperBuilderCustomizer keepTheGivenOffset() {
    return builder -> builder.disable(DateTimeFeature.ADJUST_DATES_TO_CONTEXT_TIME_ZONE);
  }
}
