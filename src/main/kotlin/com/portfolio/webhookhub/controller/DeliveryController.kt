package com.portfolio.webhookhub.controller

import com.portfolio.webhookhub.domain.DeliveryStatus
import com.portfolio.webhookhub.dto.DeliveryResponse
import com.portfolio.webhookhub.service.DeliveryService
import io.swagger.v3.oas.annotations.Operation
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/deliveries")
class DeliveryController(
	private val deliveryService: DeliveryService,
) {
	@GetMapping
	@Operation(summary = "List deliveries", description = "Optionally filter by delivery status.")
	fun getDeliveries(
		@RequestParam status: DeliveryStatus?,
	): ResponseEntity<List<DeliveryResponse>> =
		ResponseEntity.ok(deliveryService.getDeliveries(status))

	@GetMapping("/{deliveryId}")
	@Operation(summary = "Get a delivery")
	fun getDelivery(
		@PathVariable deliveryId: Long,
	): ResponseEntity<DeliveryResponse> =
		ResponseEntity.ok(deliveryService.getDelivery(deliveryId))

	@PostMapping("/{deliveryId}/retry")
	@Operation(summary = "Manually retry a delivery")
	fun retryDelivery(
		@PathVariable deliveryId: Long,
	): ResponseEntity<DeliveryResponse> =
		ResponseEntity.ok(deliveryService.retryDelivery(deliveryId))
}
