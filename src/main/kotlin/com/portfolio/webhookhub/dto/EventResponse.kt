package com.portfolio.webhookhub.dto

import java.time.Instant

data class EventResponse(
	val id: Long,
	val eventType: String,
	val payload: String,
	val createdAt: Instant,
)
