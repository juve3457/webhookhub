package com.portfolio.webhookhub.controller

import com.portfolio.webhookhub.dto.CreateEndpointRequest
import com.portfolio.webhookhub.dto.EndpointResponse
import com.portfolio.webhookhub.dto.UpdateEndpointStatusRequest
import com.portfolio.webhookhub.service.EndpointService
import io.swagger.v3.oas.annotations.Operation
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.servlet.support.ServletUriComponentsBuilder

@RestController
@RequestMapping("/api/endpoints")
class EndpointController(
	private val endpointService: EndpointService,
) {
	@PostMapping
	@Operation(summary = "Register a webhook endpoint")
	fun createEndpoint(
		@Valid @RequestBody request: CreateEndpointRequest,
	): ResponseEntity<EndpointResponse> {
		val response = endpointService.createEndpoint(request)
		val location = ServletUriComponentsBuilder.fromCurrentRequest()
			.path("/{endpointId}")
			.buildAndExpand(response.id)
			.toUri()
		return ResponseEntity.created(location).body(response)
	}

	@GetMapping
	@Operation(summary = "List webhook endpoints")
	fun getAllEndpoints(): ResponseEntity<List<EndpointResponse>> =
		ResponseEntity.ok(endpointService.getAllEndpoints())

	@GetMapping("/{endpointId}")
	@Operation(summary = "Get a webhook endpoint")
	fun getEndpoint(
		@PathVariable endpointId: Long,
	): ResponseEntity<EndpointResponse> =
		ResponseEntity.ok(endpointService.getEndpoint(endpointId))

	@PatchMapping("/{endpointId}/status")
	@Operation(summary = "Enable or disable a webhook endpoint")
	fun updateStatus(
		@PathVariable endpointId: Long,
		@Valid @RequestBody request: UpdateEndpointStatusRequest,
	): ResponseEntity<EndpointResponse> =
		ResponseEntity.ok(endpointService.updateStatus(endpointId, request.active))
}
