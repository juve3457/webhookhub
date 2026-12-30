package com.portfolio.webhookhub.repository

import com.portfolio.webhookhub.domain.DeliveryStatus
import com.portfolio.webhookhub.domain.WebhookDelivery
import org.springframework.data.jpa.repository.JpaRepository
import java.time.Instant

interface WebhookDeliveryRepository : JpaRepository<WebhookDelivery, Long> {
	fun findTop50ByStatusInAndNextAttemptAtBeforeOrderByNextAttemptAtAsc(
		statuses: Collection<DeliveryStatus>,
		now: Instant,
	): List<WebhookDelivery>

	fun findAllByOrderByCreatedAtDesc(): List<WebhookDelivery>

	fun findAllByStatusOrderByCreatedAtDesc(status: DeliveryStatus): List<WebhookDelivery>
}
