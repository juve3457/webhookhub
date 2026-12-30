package com.portfolio.webhookhub.exception

class DeliveryNotFoundException(val deliveryId: Long) :
	RuntimeException("Webhook delivery $deliveryId not found")
