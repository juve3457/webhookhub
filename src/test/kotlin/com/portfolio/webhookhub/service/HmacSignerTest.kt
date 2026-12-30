package com.portfolio.webhookhub.service

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class HmacSignerTest {
	private val signer = HmacSigner()

	@Test
	fun `produces deterministic known HMAC output`() {
		assertEquals(
			"sha256=b82fcb791acec57859b989b430a826488ce2e479fdf92326bd0a2e8375a42ba4",
			signer.sign("payload", "secret"),
		)
	}

	@Test
	fun `returns lowercase hex with sha256 prefix`() {
		val signature = signer.sign("payload", "secret")
		assertTrue(signature.startsWith("sha256="))
		assertTrue(signature.removePrefix("sha256=").matches(Regex("[0-9a-f]{64}")))
	}

	@Test
	fun `different payload or secret produces different signature`() {
		val original = signer.sign("payload", "secret")
		assertNotEquals(original, signer.sign("other-payload", "secret"))
		assertNotEquals(original, signer.sign("payload", "other-secret"))
	}
}
