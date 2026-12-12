package ro.warren.crypto

import ro.warren.model.E2eCipher
import java.security.GeneralSecurityException
import java.security.PrivateKey
import java.security.PublicKey
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyAgreement
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Criptare end-to-end de la copil spre părinte (schema ECIES).
 *
 * Copilul cunoaște doar cheia publică a părintelui, primită prin codul QR. Pentru fiecare mesaj:
 * 1. generează o pereche de chei de unică folosință;
 * 2. calculează un secret comun cu cheia publică a părintelui (ECDH, P-256);
 * 3. din secret face o cheie AES-256 (HKDF-SHA256), legată de perechea părinte–copil;
 * 4. criptează mesajul cu AES-GCM, care detectează și orice modificare pe drum.
 *
 * Doar cheia privată a părintelui poate reface secretul. Serverul vede doar octeți fără sens.
 *
 * Formatul unui mesaj: `[versiune: 1][cheia de unică folosință: 91][nonce: 12][text criptat + tag: n+16]`.
 *
 * @param recipientPublic cheia publică a părintelui
 * @param recipientPrivate cheia privată a părintelui; există doar pe telefonul lui, deci copilul nu poate decripta
 * @param pairId identificatorul perechii; un mesaj criptat pentru altă pereche nu se decriptează
 */
class EciesCipher(
    private val recipientPublic: PublicKey,
    private val recipientPrivate: PrivateKey? = null,
    pairId: String,
    private val random: SecureRandom = SecureRandom(),
) : E2eCipher {
    private val info = "warren-ecies-v1|$pairId".toByteArray()

    override fun encrypt(plaintext: ByteArray): ByteArray {
        val ephemeral = WarrenKeys.generate()
        val ephemeralPublic = WarrenKeys.encodePublic(ephemeral.public)
        check(ephemeralPublic.size == WarrenKeys.PUBLIC_KEY_SIZE)

        val key = deriveKey(ephemeral.private, recipientPublic, ephemeralPublic)
        val nonce = ByteArray(NONCE_SIZE).also(random::nextBytes)
        val header = byteArrayOf(VERSION) + ephemeralPublic

        val sealed = aes(Cipher.ENCRYPT_MODE, key, nonce, header).doFinal(plaintext)
        return header + nonce + sealed
    }

    /** @throws GeneralSecurityException dacă mesajul a fost modificat, e pentru altă pereche sau lipsește cheia privată */
    override fun decrypt(ciphertext: ByteArray): ByteArray {
        val privateKey = recipientPrivate
            ?: throw GeneralSecurityException("Doar telefonul părintelui poate decripta")
        if (ciphertext.size < HEADER_SIZE + NONCE_SIZE + TAG_SIZE || ciphertext[0] != VERSION) {
            throw GeneralSecurityException("Mesaj Warren invalid")
        }
        val header = ciphertext.copyOfRange(0, HEADER_SIZE)
        val ephemeralPublic = WarrenKeys.decodePublic(header.copyOfRange(1, HEADER_SIZE))
            ?: throw GeneralSecurityException("Cheie de unică folosință invalidă")
        val nonce = ciphertext.copyOfRange(HEADER_SIZE, HEADER_SIZE + NONCE_SIZE)

        val key = deriveKey(privateKey, ephemeralPublic, header.copyOfRange(1, HEADER_SIZE))
        return aes(Cipher.DECRYPT_MODE, key, nonce, header)
            .doFinal(ciphertext, HEADER_SIZE + NONCE_SIZE, ciphertext.size - HEADER_SIZE - NONCE_SIZE)
    }

    private fun deriveKey(own: PrivateKey, peer: PublicKey, ephemeralPublic: ByteArray): SecretKeySpec {
        val secret = KeyAgreement.getInstance("ECDH").apply {
            init(own)
            doPhase(peer, true)
        }.generateSecret()
        return SecretKeySpec(Hkdf.derive(secret, salt = ephemeralPublic, info = info), "AES")
    }

    private fun aes(mode: Int, key: SecretKeySpec, nonce: ByteArray, aad: ByteArray): Cipher =
        Cipher.getInstance("AES/GCM/NoPadding").apply {
            init(mode, key, GCMParameterSpec(TAG_SIZE * 8, nonce))
            updateAAD(aad)
        }

    private companion object {
        const val VERSION: Byte = 1
        const val HEADER_SIZE = 1 + WarrenKeys.PUBLIC_KEY_SIZE
        const val NONCE_SIZE = 12
        const val TAG_SIZE = 16
    }
}
