package com.portfolio.webhookhub.config

import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.client.JdkClientHttpRequestFactory
import org.springframework.web.client.RestClient
import java.net.http.HttpClient
import java.time.Duration

@Configuration
class RestClientConfig(
	@Value("\${app.webhook.timeout-ms:5000}")
	private val timeoutMs: Long,
) {
	@Bean
	fun restClient(): RestClient {
		val httpClient = HttpClient.newBuilder()
			.connectTimeout(Duration.ofMillis(timeoutMs))
			.build()
		val requestFactory = JdkClientHttpRequestFactory(httpClient)
		requestFactory.setReadTimeout(Duration.ofMillis(timeoutMs))
		return RestClient.builder()
			.requestFactory(requestFactory)
			.build()
	}
}
