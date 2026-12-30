package com.portfolio.webhookhub.service

import com.portfolio.webhookhub.domain.DeliveryStatus
import com.portfolio.webhookhub.domain.WebhookDelivery
import com.portfolio.webhookhub.domain.WebhookEvent
import com.portfolio.webhookhub.dto.EventResponse
import com.portfolio.webhookhub.dto.PublishEventRequest
import com.portfolio.webhookhub.dto.PublishEventResponse
import com.portfolio.webhookhub.exception.EventNotFoundException
import com.portfolio.webhookhub.repository.WebhookDeliveryRepository
import com.portfolio.webhookhub.repository.WebhookEndpointRepository
import com.portfolio.webhookhub.repository.WebhookEventRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import tools.jackson.databind.ObjectMapper
import java.time.Instant
import java.util.Locale

@Service
class EventService(
	private val objectMapper: ObjectMapper,
	private val webhookEventRepository: WebhookEventRepository,
	private val webhookEndpointRepository: WebhookEndpointRepository,
	private val webhookDeliveryRepository: WebhookDeliveryRepository,
) {
	@Transactional
	fun publishEvent(request: PublishEventRequest): PublishEventResponse {
		val normalizedEventType = request.eventType.trim().lowercase(Locale.ROOT)
		val event = webhookEventRepository.save(
			WebhookEvent(
				eventType = normalizedEventType,
				payload = objectMapper.writeValueAsString(request.payload),
			),
		)

		val matchingEndpoints = webhookEndpointRepository.findAllByActiveTrue()
			.filter { endpoint ->
				endpoint.eventTypes
					.split(',')
					.map { it.trim().lowercase(Locale.ROOT) }
					.contains(normalizedEventType)
			}

		val deliveries = matchingEndpoints.map { endpoint ->
			WebhookDelivery(
				endpoint = endpoint,
				event = event,
				status = DeliveryStatus.PENDING,
				attemptCount = 0,
				nextAttemptAt = Instant.now(),
			)
		}
		webhookDeliveryRepository.saveAll(deliveries)

		return PublishEventResponse(
			eventId = event.id!!,
			eventType = event.eventType,
			queuedDeliveries = deliveries.size,
			createdAt = event.createdAt,
		)
	}

	@Transactional(readOnly = true)
	fun getEvent(eventId: Long): EventResponse =
		toResponse(findEvent(eventId))

	@Transactional(readOnly = true)
	fun getAllEvents(): List<EventResponse> =
		webhookEventRepository.findAllByOrderByCreatedAtDesc().map(::toResponse)

	private fun findEvent(eventId: Long): WebhookEvent =
		webhookEventRepository.findById(eventId)
			.orElseThrow { EventNotFoundException(eventId) }

	private fun toResponse(event: WebhookEvent): EventResponse =
		EventResponse(
			id = event.id ?: error("Saved webhook event missing an id"),
			eventType = event.eventType,
			payload = event.payload,
			createdAt = event.createdAt,
		)
}
