package com.portfolio.webhookhub.repository

import com.portfolio.webhookhub.domain.WebhookEndpoint
import org.springframework.data.jpa.repository.JpaRepository

interface WebhookEndpointRepository : JpaRepository<WebhookEndpoint, Long> {
	fun findAllByActiveTrue(): List<WebhookEndpoint>
	fun findAllByOrderByCreatedAtDesc(): List<WebhookEndpoint>
}
