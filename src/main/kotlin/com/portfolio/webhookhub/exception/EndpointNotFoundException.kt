package com.portfolio.webhookhub.exception

class EndpointNotFoundException(val endpointId: Long) :
	RuntimeException("Webhook endpoint $endpointId not found")
