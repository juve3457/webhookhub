package com.portfolio.webhookhub.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import tools.jackson.databind.JsonNode

data class PublishEventRequest(
	@field:NotBlank
	val eventType: String,

	@field:NotNull
	val payload: JsonNode,
)
