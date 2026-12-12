package ro.warren.crypto

import java.security.KeyFactory
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.PrivateKey
import java.security.PublicKey
import java.security.spec.ECGenParameterSpec
import java.security.spec.PKCS8EncodedKeySpec
import java.security.spec.X509EncodedKeySpec

/**
 * Cheile de pe telefonul părintelui: o pereche EC pe curba P-256.
 *
 * Am ales P-256 în loc de X25519 pentru că merge pe orice Android de la versiunea 8,
 * fără biblioteci în plus. X25519 apare în Android abia de la versiunea 13.
 *
 * Cheia publică pleacă spre copil în codul QR. Cheia privată nu pleacă niciodată de pe telefonul părintelui.
 */
object WarrenKeys {
    private const val CURVE = "secp256r1"

    /** Lungimea cheii publice codate X.509 pe P-256. */
    const val PUBLIC_KEY_SIZE = 91

    fun generate(): KeyPair =
        KeyPairGenerator.getInstance("EC").apply { initialize(ECGenParameterSpec(CURVE)) }.generateKeyPair()

    fun encodePublic(key: PublicKey): ByteArray = key.encoded

    /** Întoarce null pentru orice nu e o cheie publică P-256 validă. */
    fun decodePublic(bytes: ByteArray): PublicKey? =
        if (bytes.size != PUBLIC_KEY_SIZE) null
        else runCatching { KeyFactory.getInstance("EC").generatePublic(X509EncodedKeySpec(bytes)) }.getOrNull()

    fun encodePrivate(key: PrivateKey): ByteArray = key.encoded

    fun decodePrivate(bytes: ByteArray): PrivateKey? =
        runCatching { KeyFactory.getInstance("EC").generatePrivate(PKCS8EncodedKeySpec(bytes)) }.getOrNull()
}
