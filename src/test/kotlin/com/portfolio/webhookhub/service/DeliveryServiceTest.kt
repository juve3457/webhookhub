package com.portfolio.webhookhub.service

import com.portfolio.webhookhub.domain.DeliveryStatus
import com.portfolio.webhookhub.domain.WebhookDelivery
import com.portfolio.webhookhub.domain.WebhookEndpoint
import com.portfolio.webhookhub.domain.WebhookEvent
import com.portfolio.webhookhub.repository.WebhookDeliveryRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`
import java.time.Instant
import java.util.Optional

class DeliveryServiceTest {
	private val repository = mock(WebhookDeliveryRepository::class.java)
	private val service = DeliveryService(
		repository,
		HmacSigner(),
		org.springframework.web.client.RestClient.builder().build(),
		5,
	)

	@Test
	fun `backoff schedule follows required exponential values`() {
		assertEquals(10L, service.backoffSeconds(1))
		assertEquals(30L, service.backoffSeconds(2))
		assertEquals(120L, service.backoffSeconds(3))
		assertEquals(600L, service.backoffSeconds(4))
		assertEquals(1800L, service.backoffSeconds(5))
		assertEquals(1800L, service.backoffSeconds(99))
	}

	@Test
	fun `retry resets status and attempt count`() {
		val endpoint = WebhookEndpoint(
			id = 10L,
			url = "https://example.com/webhook",
			secret = "whsec_test",
			eventTypes = "order.confirmed",
		)
		val event = WebhookEvent(
			id = 20L,
			eventType = "order.confirmed",
			payload = """{"orderId":42}""",
		)
		val delivery = WebhookDelivery(
			id = 30L,
			endpoint = endpoint,
			event = event,
			status = DeliveryStatus.DEAD_LETTER,
			attemptCount = 5,
			nextAttemptAt = Instant.now().plusSeconds(1800),
			lastError = "HTTP 500",
		)
		`when`(repository.findById(30L)).thenReturn(Optional.of(delivery))
		`when`(repository.save(any(WebhookDelivery::class.java))).thenAnswer { invocation ->
			invocation.arguments[0] as WebhookDelivery
		}

		val response = service.retryDelivery(30L)

		assertEquals(DeliveryStatus.PENDING, response.status)
		assertEquals(0, response.attemptCount)
		assertEquals(null, delivery.lastError)
	}
}
