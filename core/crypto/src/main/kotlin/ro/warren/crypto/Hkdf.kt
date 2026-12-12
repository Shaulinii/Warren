package ro.warren.crypto

import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/** HKDF cu HMAC-SHA256 (RFC 5869). Transformă secretul ECDH într-o cheie AES. */
internal object Hkdf {
    private const val HMAC = "HmacSHA256"

    fun derive(secret: ByteArray, salt: ByteArray, info: ByteArray, length: Int = 32): ByteArray {
        require(length in 1..255 * 32)
        val prk = hmac(salt.takeIf { it.isNotEmpty() } ?: ByteArray(32), secret)
        val out = ByteArray(length)
        var block = ByteArray(0)
        var written = 0
        var counter = 1
        while (written < length) {
            block = hmac(prk, block + info + byteArrayOf(counter.toByte()))
            val n = minOf(block.size, length - written)
            block.copyInto(out, written, 0, n)
            written += n
            counter++
        }
        return out
    }

    private fun hmac(key: ByteArray, data: ByteArray): ByteArray =
        Mac.getInstance(HMAC).apply { init(SecretKeySpec(key, HMAC)) }.doFinal(data)
}
