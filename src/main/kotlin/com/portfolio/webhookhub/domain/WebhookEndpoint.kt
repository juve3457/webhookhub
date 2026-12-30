package com.portfolio.webhookhub.domain

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant

@Entity
@Table(name = "webhook_endpoints")
class WebhookEndpoint(
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	var id: Long? = null,

	@Column(nullable = false, length = 500)
	var url: String = "",

	@Column(length = 255)
	var description: String? = null,

	@Column(nullable = false, length = 128)
	var secret: String = "",

	@Column(name = "event_types", nullable = false, length = 500)
	var eventTypes: String = "",

	@Column(nullable = false)
	var active: Boolean = true,

	@Column(name = "created_at", nullable = false, updatable = false)
	var createdAt: Instant = Instant.now(),

	@Column(name = "updated_at", nullable = false)
	var updatedAt: Instant = Instant.now(),
)
