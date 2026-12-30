package com.portfolio.webhookhub.config

import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Info
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class OpenApiConfig {
	@Bean
	fun openApi(): OpenAPI =
		OpenAPI().info(
			Info()
				.title("Webhook & Notification Engine API")
				.description("Webhook endpoint registration, event ingestion, transactional outbox, signed delivery, monitoring, and retry API.")
				.version("1.0.0"),
		)
}
