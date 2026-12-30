package com.portfolio.webhookhub

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableScheduling

@SpringBootApplication
@EnableScheduling
class WebhookhubApplication

fun main(args: Array<String>) {
	runApplication<WebhookhubApplication>(*args)
}
