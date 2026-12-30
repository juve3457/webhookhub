package com.portfolio.webhookhub.service

import org.springframework.stereotype.Component
import java.util.HexFormat
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

@Component
class HmacSigner {
	fun sign(payload: String, secret: String): String {
		val mac = Mac.getInstance("HmacSHA256")
		mac.init(SecretKeySpec(secret.toByteArray(Charsets.UTF_8), "HmacSHA256"))
		val digest = mac.doFinal(payload.toByteArray(Charsets.UTF_8))
		return "sha256=" + HexFormat.of().formatHex(digest)
	}
}
