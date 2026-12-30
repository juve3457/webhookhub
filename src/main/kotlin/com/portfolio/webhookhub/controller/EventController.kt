package com.portfolio.webhookhub.controller

import com.portfolio.webhookhub.dto.EventResponse
import com.portfolio.webhookhub.dto.PublishEventRequest
import com.portfolio.webhookhub.dto.PublishEventResponse
import com.portfolio.webhookhub.service.EventService
import io.swagger.v3.oas.annotations.Operation
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/events")
class EventController(
	private val eventService: EventService,
) {
	@PostMapping
	@Operation(summary = "Publish an event to the transactional outbox")
	fun publishEvent(
		@Valid @RequestBody request: PublishEventRequest,
	): ResponseEntity<PublishEventResponse> =
		ResponseEntity.status(HttpStatus.ACCEPTED)
			.body(eventService.publishEvent(request))

	@GetMapping
	@Operation(summary = "List published events")
	fun getAllEvents(): ResponseEntity<List<EventResponse>> =
		ResponseEntity.ok(eventService.getAllEvents())

	@GetMapping("/{eventId}")
	@Operation(summary = "Get a published event")
	fun getEvent(
		@PathVariable eventId: Long,
	): ResponseEntity<EventResponse> =
		ResponseEntity.ok(eventService.getEvent(eventId))
}
