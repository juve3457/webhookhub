package com.portfolio.webhookhub.exception

class EventNotFoundException(val eventId: Long) :
	RuntimeException("Webhook event $eventId not found")
