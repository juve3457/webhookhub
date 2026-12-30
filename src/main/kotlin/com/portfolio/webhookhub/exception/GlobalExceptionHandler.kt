package com.portfolio.webhookhub.exception

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import java.time.Instant

@RestControllerAdvice
class GlobalExceptionHandler {
	@ExceptionHandler(EndpointNotFoundException::class)
	fun handleEndpointNotFound(exception: EndpointNotFoundException): ResponseEntity<ErrorResponse> =
		ResponseEntity.status(HttpStatus.NOT_FOUND).body(
			ErrorResponse(
				status = HttpStatus.NOT_FOUND.value(),
				message = exception.message ?: "Webhook endpoint not found",
				timestamp = Instant.now(),
			),
		)

	@ExceptionHandler(EventNotFoundException::class)
	fun handleEventNotFound(exception: EventNotFoundException): ResponseEntity<ErrorResponse> =
		ResponseEntity.status(HttpStatus.NOT_FOUND).body(
			ErrorResponse(
				status = HttpStatus.NOT_FOUND.value(),
				message = exception.message ?: "Webhook event not found",
				timestamp = Instant.now(),
			),
		)

	@ExceptionHandler(DeliveryNotFoundException::class)
	fun handleDeliveryNotFound(exception: DeliveryNotFoundException): ResponseEntity<ErrorResponse> =
		ResponseEntity.status(HttpStatus.NOT_FOUND).body(
			ErrorResponse(
				status = HttpStatus.NOT_FOUND.value(),
				message = exception.message ?: "Webhook delivery not found",
				timestamp = Instant.now(),
			),
		)

	@ExceptionHandler(MethodArgumentNotValidException::class)
	fun handleValidation(exception: MethodArgumentNotValidException): ResponseEntity<ValidationErrorResponse> {
		val fieldErrors = exception.bindingResult.fieldErrors.associate {
			it.field to (it.defaultMessage ?: "Invalid value")
		}
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
			ValidationErrorResponse(
				status = HttpStatus.BAD_REQUEST.value(),
				message = "Validation failed",
				timestamp = Instant.now(),
				fieldErrors = fieldErrors,
			),
		)
	}
}

data class ErrorResponse(
	val status: Int,
	val message: String,
	val timestamp: Instant,
)

data class ValidationErrorResponse(
	val status: Int,
	val message: String,
	val timestamp: Instant,
	val fieldErrors: Map<String, String>,
)
