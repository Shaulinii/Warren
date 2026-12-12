# core:crypto: criptarea end-to-end

Implementează `E2eCipher`. Tot ce pleacă spre părinte trece pe aici.

Stare: **de implementat.** Acum există doar `DevOnlyPlaintextCipher`, care **nu criptează nimic** și ține locul până la implementarea reală.

Planul: perechi de chei X25519 generate pe fiecare telefon, cheia publică a părintelui transmisă prin codul QR la asociere, mesajele criptate cu AES-GCM.
