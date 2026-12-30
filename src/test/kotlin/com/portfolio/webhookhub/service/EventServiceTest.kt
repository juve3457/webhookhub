package com.portfolio.webhookhub.service

import com.portfolio.webhookhub.domain.WebhookEndpoint
import com.portfolio.webhookhub.domain.WebhookDelivery
import com.portfolio.webhookhub.domain.WebhookEvent
import com.portfolio.webhookhub.dto.PublishEventRequest
import com.portfolio.webhookhub.repository.WebhookDeliveryRepository
import com.portfolio.webhookhub.repository.WebhookEndpointRepository
import com.portfolio.webhookhub.repository.WebhookEventRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.mockito.ArgumentMatchers.any
import org.mockito.ArgumentMatchers.argThat
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import tools.jackson.databind.ObjectMapper

class EventServiceTest {
	private val eventRepository = mock(WebhookEventRepository::class.java)
	private val endpointRepository = mock(WebhookEndpointRepository::class.java)
	private val deliveryRepository = mock(WebhookDeliveryRepository::class.java)
	private val objectMapper = ObjectMapper()
	private val service = EventService(
		objectMapper,
		eventRepository,
		endpointRepository,
		deliveryRepository,
	)

	@Test
	fun `publish normalizes event type and creates deliveries only for subscribed active endpoints`() {
		val subscribed = WebhookEndpoint(
			id = 10L,
			url = "https://subscribed.example/webhook",
			secret = "whsec_subscribed",
			eventTypes = "order.confirmed,stock.low",
			active = true,
		)
		val unsubscribed = WebhookEndpoint(
			id = 11L,
			url = "https://unsubscribed.example/webhook",
			secret = "whsec_unsubscribed",
			eventTypes = "stock.low",
			active = true,
		)
		`when`(endpointRepository.findAllByActiveTrue()).thenReturn(listOf(subscribed, unsubscribed))
		`when`(eventRepository.save(any(WebhookEvent::class.java))).thenAnswer { invocation ->
			(invocation.arguments[0] as WebhookEvent).apply { id = 100L }
		}

		val response = service.publishEvent(
			PublishEventRequest(
				eventType = "  ORDER.CONFIRMED ",
				payload = objectMapper.readTree("""{"orderId":42}"""),
			),
		)

		assertEquals("order.confirmed", response.eventType)
		assertEquals(1, response.queuedDeliveries)
		verify(deliveryRepository).saveAll(
			argThat<Iterable<WebhookDelivery>> { deliveries ->
				deliveries.toList().single().endpoint.id == 10L
			},
		)
	}
}
