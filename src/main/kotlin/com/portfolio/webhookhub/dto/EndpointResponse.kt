package com.portfolio.webhookhub.dto

import java.time.Instant

data class EndpointResponse(
	val id: Long,
	val url: String,
	val description: String?,
	val secret: String,
	val eventTypes: List<String>,
	val active: Boolean,
	val createdAt: Instant,
	val updatedAt: Instant,
)
