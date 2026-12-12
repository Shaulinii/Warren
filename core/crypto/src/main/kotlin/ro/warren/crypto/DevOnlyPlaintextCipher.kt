package ro.warren.crypto

import ro.warren.model.E2eCipher

/**
 * NU CRIPTEAZĂ NIMIC. Există doar ca restul aplicației să poată fi construit
 * înainte de criptarea reală.
 *
 * TODO: înlocuit cu o implementare reală (X25519 + AES-GCM, cheile schimbate prin QR).
 */
class DevOnlyPlaintextCipher : E2eCipher {
    override fun encrypt(plaintext: ByteArray): ByteArray = plaintext.copyOf()
    override fun decrypt(ciphertext: ByteArray): ByteArray = ciphertext.copyOf()
}
