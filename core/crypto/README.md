# core:crypto: criptarea end-to-end

Implementează `E2eCipher`. Tot ce pleacă spre părinte trece pe aici.

Stare: **funcțional**, cu teste (inclusiv vectorii de test din RFC 5869).

## Cum funcționează (ECIES)

- Părintele are o pereche de chei EC pe curba P-256 (`WarrenKeys`). Cheia publică ajunge la copil prin codul QR. Cheia privată nu pleacă niciodată de pe telefonul părintelui.
- Pentru fiecare mesaj, copilul generează o cheie de unică folosință, calculează cu ea și cu cheia publică a părintelui un secret comun (ECDH), din care face o cheie AES-256 (HKDF-SHA256, legată de `pairId`).
- Mesajul e criptat cu AES-GCM: orice octet modificat pe drum e detectat.
- Doar cheia privată a părintelui poate reface secretul. Serverul și chiar telefonul copilului nu pot decripta.

Formatul: `[versiune: 1][cheia de unică folosință: 91][nonce: 12][text criptat + tag: n+16]`.

De ce P-256 și nu X25519: X25519 apare în Android abia de la versiunea 13, iar noi suportăm de la 8. P-256 merge peste tot, fără biblioteci în plus.

## Fișiere

- `WarrenKeys.kt`: generarea, codarea și refacerea cheilor.
- `EciesCipher.kt`: criptarea și decriptarea.
- `Hkdf.kt`: derivarea cheii AES din secretul ECDH.

## Limite cunoscute

- Cheia privată a părintelui va fi salvată în SharedPreferences, nu în Android Keystore (Keystore nu face ECDH pe toate versiunile). E suficient pentru prototip.
