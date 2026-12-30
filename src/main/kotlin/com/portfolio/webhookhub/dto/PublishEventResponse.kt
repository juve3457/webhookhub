package com.portfolio.webhookhub.dto

import java.time.Instant

data class PublishEventResponse(
	val eventId: Long,
	val eventType: String,
	val queuedDeliveries: Int,
	val createdAt: Instant,
)
