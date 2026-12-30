package com.portfolio.webhookhub.service

import com.portfolio.webhookhub.domain.WebhookEndpoint
import com.portfolio.webhookhub.dto.CreateEndpointRequest
import com.portfolio.webhookhub.dto.EndpointResponse
import com.portfolio.webhookhub.exception.EndpointNotFoundException
import com.portfolio.webhookhub.repository.WebhookEndpointRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.security.SecureRandom
import java.time.Instant
import java.util.HexFormat
import java.util.Locale

@Service
class EndpointService(
	private val endpointRepository: WebhookEndpointRepository,
) {
	private val secureRandom = SecureRandom()

	@Transactional
	fun createEndpoint(request: CreateEndpointRequest): EndpointResponse {
		val normalizedEventTypes = request.eventTypes
			.map { it.trim().lowercase(Locale.ROOT) }
			.filter { it.isNotBlank() }
			.distinct()

		val endpoint = WebhookEndpoint(
			url = request.url,
			description = request.description,
			secret = generateSecret(),
			eventTypes = normalizedEventTypes.joinToString(","),
		)
		val savedEndpoint = endpointRepository.save(endpoint)
		return toResponse(savedEndpoint)
	}

	@Transactional(readOnly = true)
	fun getEndpoint(endpointId: Long): EndpointResponse =
		toResponse(findEndpoint(endpointId))

	@Transactional(readOnly = true)
	fun getAllEndpoints(): List<EndpointResponse> =
		endpointRepository.findAllByOrderByCreatedAtDesc().map(::toResponse)

	@Transactional
	fun updateStatus(endpointId: Long, active: Boolean): EndpointResponse {
		val endpoint = findEndpoint(endpointId)
		endpoint.active = active
		endpoint.updatedAt = Instant.now()
		return toResponse(endpointRepository.save(endpoint))
	}

	private fun findEndpoint(endpointId: Long): WebhookEndpoint =
		endpointRepository.findById(endpointId)
			.orElseThrow { EndpointNotFoundException(endpointId) }

	private fun generateSecret(): String {
		val bytes = ByteArray(16)
		secureRandom.nextBytes(bytes)
		return "whsec_" + HexFormat.of().formatHex(bytes)
	}

	private fun toResponse(endpoint: WebhookEndpoint): EndpointResponse =
		EndpointResponse(
			id = endpoint.id ?: error("Saved webhook endpoint missing an id"),
			url = endpoint.url,
			description = endpoint.description,
			secret = endpoint.secret,
			eventTypes = endpoint.eventTypes
				.split(',')
				.filter { it.isNotBlank() },
			active = endpoint.active,
			createdAt = endpoint.createdAt,
			updatedAt = endpoint.updatedAt,
		)
}
