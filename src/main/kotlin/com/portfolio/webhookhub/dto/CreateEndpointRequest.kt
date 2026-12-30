package com.portfolio.webhookhub.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotEmpty
import jakarta.validation.constraints.Pattern

data class CreateEndpointRequest(
	@field:NotBlank
	@field:Pattern(
		regexp = "^https?://.+",
		message = "URL must start with http:// or https://",
	)
	val url: String,

	val description: String? = null,

	@field:NotEmpty
	val eventTypes: List<String>,
)
