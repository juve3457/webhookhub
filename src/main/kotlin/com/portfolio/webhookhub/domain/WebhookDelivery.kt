package com.portfolio.webhookhub.domain

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.time.Instant

@Entity
@Table(name = "webhook_deliveries")
class WebhookDelivery(
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	var id: Long? = null,

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "endpoint_id", nullable = false)
	var endpoint: WebhookEndpoint = WebhookEndpoint(),

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "event_id", nullable = false)
	var event: WebhookEvent = WebhookEvent(),

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	var status: DeliveryStatus = DeliveryStatus.PENDING,

	@Column(name = "attempt_count", nullable = false)
	var attemptCount: Int = 0,

	@Column(name = "next_attempt_at", nullable = false)
	var nextAttemptAt: Instant = Instant.now(),

	@Column(name = "last_http_status")
	var lastHttpStatus: Int? = null,

	@Column(name = "last_error", columnDefinition = "TEXT")
	var lastError: String? = null,

	@Column(name = "delivered_at")
	var deliveredAt: Instant? = null,

	@Column(name = "created_at", nullable = false, updatable = false)
	var createdAt: Instant = Instant.now(),

	@Column(name = "updated_at", nullable = false)
	var updatedAt: Instant = Instant.now(),
)
