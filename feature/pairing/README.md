# feature:pairing: asocierea prin QR

Stare: **implementat**, cu confirmare automată: după scanare, telefonul copilului anunță releul, iar telefonul părintelui trece singur la panou.

Părintele generează o pereche de chei P-256 și un `pairId`, le afișează într-un cod QR, iar copilul le scanează cu camera fără a avea nevoie de permisiunea `CAMERA`.

## Formatul codului QR

```text
warren://pair?v=1&id=<pairId>&pk=<cheia publică a părintelui>[&age=<vârsta>]
```

- `v`: versiunea formatului (`1`; orice altă versiune este refuzată).
- `id`: identificatorul perechii (`pairId`, UUID aleator generat de părinte).
- `pk`: cheia publică P-256 a părintelui (91 de octeți, codată X.509) în Base64 URL-safe fără `=` la final (122 de caractere). Cheia privată rămâne exclusiv pe telefonul părintelui.
- `age` (opțional): vârsta copilului, 3–18, aleasă de părinte în `ChildNameScreen`. Telefonul copilului o salvează și alege designul. Un cod fără `age` rămâne valid; o vârstă greșită e refuzată.

## Fișiere și roluri

- [`PairingPayload.kt`](src/main/kotlin/ro/warren/feature/pairing/PairingPayload.kt): codarea, decodarea și validarea (inclusiv prin `WarrenKeys.decodePublic`) în Kotlin pur.
- [`QrCode.kt`](src/main/kotlin/ro/warren/feature/pairing/QrCode.kt): `QrCode(text)` desenează codul cu ZXing pe `Canvas`, alb-negru indiferent de tema sistemului.
- [`ParentPairingScreen.kt`](src/main/kotlin/ro/warren/feature/pairing/ParentPairingScreen.kt): ecranul părintelui cu codul QR și „Aștept telefonul copilului…”; în build-ul debug are și „Confirmă manual”.
- [`ChildPairingScreen.kt`](src/main/kotlin/ro/warren/feature/pairing/ChildPairingScreen.kt): ecranul copilului cu scanarea prin Google Play Services Code Scanner.
- [`PairingPayloadTest.kt`](src/test/kotlin/ro/warren/feature/pairing/PairingPayloadTest.kt): teste unitare pentru codare/decodare și cazuri invalide.

## Contractul ecranelor

Ecranele nu accesează `SettingsStore` direct; salvarea și generarea cheilor se fac în `app` (`PairingFlow.kt`):

```kotlin
@Composable fun ParentPairingScreen(payload: PairingPayload, onDone: () -> Unit)
@Composable fun ChildPairingScreen(onPaired: (PairingPayload) -> Unit, showDemoButton: Boolean = false)
```

## Debug și testare

- În build-ul de debug (`BuildConfig.DEBUG`), `ChildPairingScreen` afișează butonul **„Demo: asociază fără cameră”** pentru a nu bloca demo-ul dacă scanarea nu merge.
- La prima folosire, `play-services-code-scanner` descarcă modulul din Google Play Services și are nevoie de internet.
- Pentru a testa din nou fluxul de la zero pe telefon:
  ```bash
  adb shell pm clear ro.warren
  ```

## Adăugarea unui copil

`ChildNameScreen` cere întâi numele copilului, apoi `ParentPairingScreen` arată codul QR pentru el (cu „Anulează” când părintele are deja copii). Părintele are o singură pereche de chei pentru toți copiii. Fiecare copil primește un `pairId` nou.
