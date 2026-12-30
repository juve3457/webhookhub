package com.portfolio.webhookhub.scheduler

import com.portfolio.webhookhub.service.DeliveryService
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

@Component
class DeliveryWorkerScheduler(
	private val deliveryService: DeliveryService,
) {
	private val logger = LoggerFactory.getLogger(javaClass)

	@Scheduled(fixedRateString = "\${app.webhook.worker-interval-ms:10000}")
	fun processPendingDeliveries() {
		val processed = deliveryService.processPendingDeliveries()
		if (processed > 0) {
			logger.info("Processed {} pending webhook deliveries", processed)
		}
	}
}
