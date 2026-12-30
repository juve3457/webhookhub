package com.portfolio.webhookhub.dto

import com.portfolio.webhookhub.domain.DeliveryStatus
import java.time.Instant

data class DeliveryResponse(
	val id: Long,
	val endpointId: Long,
	val endpointUrl: String,
	val eventId: Long,
	val eventType: String,
	val status: DeliveryStatus,
	val attemptCount: Int,
	val nextAttemptAt: Instant,
	val lastHttpStatus: Int?,
	val lastError: String?,
	val deliveredAt: Instant?,
	val createdAt: Instant,
	val updatedAt: Instant,
)
