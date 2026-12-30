package com.portfolio.webhookhub.service

import com.portfolio.webhookhub.domain.DeliveryStatus
import com.portfolio.webhookhub.domain.WebhookDelivery
import com.portfolio.webhookhub.dto.DeliveryResponse
import com.portfolio.webhookhub.exception.DeliveryNotFoundException
import com.portfolio.webhookhub.repository.WebhookDeliveryRepository
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.client.RestClient
import org.springframework.web.client.RestClientResponseException
import java.time.Instant

@Service
class DeliveryService(
	private val webhookDeliveryRepository: WebhookDeliveryRepository,
	private val hmacSigner: HmacSigner,
	private val restClient: RestClient,
	@Value("\${app.webhook.max-attempts:5}")
	private val maxAttempts: Int,
) {
	@Transactional(readOnly = true)
	fun getDeliveries(status: DeliveryStatus?): List<DeliveryResponse> =
		if (status == null) {
			webhookDeliveryRepository.findAllByOrderByCreatedAtDesc()
		} else {
			webhookDeliveryRepository.findAllByStatusOrderByCreatedAtDesc(status)
		}.map(::toResponse)

	@Transactional(readOnly = true)
	fun getDelivery(deliveryId: Long): DeliveryResponse =
		toResponse(findDelivery(deliveryId))

	@Transactional
	fun retryDelivery(deliveryId: Long): DeliveryResponse {
		val delivery = findDelivery(deliveryId)
		delivery.status = DeliveryStatus.PENDING
		delivery.attemptCount = 0
		delivery.nextAttemptAt = Instant.now()
		delivery.lastError = null
		delivery.updatedAt = Instant.now()
		return toResponse(webhookDeliveryRepository.save(delivery))
	}

	@Transactional
	fun processPendingDeliveries(): Int {
		val dueDeliveries = webhookDeliveryRepository
			.findTop50ByStatusInAndNextAttemptAtBeforeOrderByNextAttemptAtAsc(
				listOf(DeliveryStatus.PENDING, DeliveryStatus.FAILED),
				Instant.now(),
			)
		dueDeliveries.forEach(::attemptDelivery)
		return dueDeliveries.size
	}

	@Transactional
	fun attemptDelivery(delivery: WebhookDelivery) {
		delivery.attemptCount += 1
		delivery.updatedAt = Instant.now()

		val signature = hmacSigner.sign(delivery.event.payload, delivery.endpoint.secret)
		try {
			val response = restClient.post()
				.uri(delivery.endpoint.url)
				.header("Content-Type", "application/json")
				.header("X-Webhook-Signature", signature)
				.header("X-Webhook-Event", delivery.event.eventType)
				.header("X-Webhook-Delivery-Id", delivery.id.toString())
				.body(delivery.event.payload)
				.retrieve()
				.toBodilessEntity()

			if (response.statusCode.is2xxSuccessful) {
				delivery.status = DeliveryStatus.DELIVERED
				delivery.lastHttpStatus = response.statusCode.value()
				delivery.lastError = null
				delivery.deliveredAt = Instant.now()
			} else {
				recordFailure(delivery, response.statusCode.value(), "HTTP ${response.statusCode.value()}")
			}
		} catch (exception: RestClientResponseException) {
			recordFailure(delivery, exception.statusCode.value(), exception.message)
		} catch (exception: Exception) {
			recordFailure(delivery, null, exception.message)
		}
		webhookDeliveryRepository.save(delivery)
	}

	private fun recordFailure(delivery: WebhookDelivery, httpStatus: Int?, error: String?) {
		delivery.lastHttpStatus = httpStatus
		delivery.lastError = error?.take(1000)
		if (delivery.attemptCount >= maxAttempts) {
			delivery.status = DeliveryStatus.DEAD_LETTER
		} else {
			delivery.status = DeliveryStatus.FAILED
			delivery.nextAttemptAt = Instant.now()
				.plusSeconds(backoffSeconds(delivery.attemptCount))
		}
	}

	fun backoffSeconds(attempt: Int): Long =
		when (attempt) {
			1 -> 10
			2 -> 30
			3 -> 120
			4 -> 600
			else -> 1800
		}

	private fun findDelivery(deliveryId: Long): WebhookDelivery =
		webhookDeliveryRepository.findById(deliveryId)
			.orElseThrow { DeliveryNotFoundException(deliveryId) }

	private fun toResponse(delivery: WebhookDelivery): DeliveryResponse =
		DeliveryResponse(
			id = delivery.id ?: error("Saved webhook delivery missing an id"),
			endpointId = delivery.endpoint.id ?: error("Webhook delivery endpoint missing an id"),
			endpointUrl = delivery.endpoint.url,
			eventId = delivery.event.id ?: error("Webhook delivery event missing an id"),
			eventType = delivery.event.eventType,
			status = delivery.status,
			attemptCount = delivery.attemptCount,
			nextAttemptAt = delivery.nextAttemptAt,
			lastHttpStatus = delivery.lastHttpStatus,
			lastError = delivery.lastError,
			deliveredAt = delivery.deliveredAt,
			createdAt = delivery.createdAt,
			updatedAt = delivery.updatedAt,
		)
}
