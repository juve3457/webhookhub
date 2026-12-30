package com.portfolio.webhookhub.repository

import com.portfolio.webhookhub.domain.WebhookEvent
import org.springframework.data.jpa.repository.JpaRepository

interface WebhookEventRepository : JpaRepository<WebhookEvent, Long> {
	fun findAllByOrderByCreatedAtDesc(): List<WebhookEvent>
}
