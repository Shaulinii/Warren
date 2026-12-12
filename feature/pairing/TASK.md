# Sarcina: asocierea prin QR (pentru Jiglau)

Citește întâi [CLAUDE.md](../../CLAUDE.md) din rădăcină. Fluxul de lucru și regulile de modularitate de acolo se aplică și aici.

**Branch:** `feature/pairing`, pornit din `feature/crisis`. Acolo e codul cel mai nou; `main` încă nu îl are.
**Timp estimat:** 2–3 ore.
**Pasul din demo:** primul pas, „Alegerea rolului, PIN-ul și asocierea prin QR”.

## Ce trebuie să se întâmple

1. Pe telefonul **părintelui**, după alegerea rolului, apare un ecran cu un cod QR și textul „Scanează codul cu telefonul copilului”.
2. Pe telefonul **copilului**, după alegerea rolului, apare un buton „Scanează codul părintelui”. Butonul deschide camera.
3. Copilul scanează codul. Telefonul lui salvează datele perechii și afișează „Asociat cu telefonul părintelui” cu un buton „Continuă”.
4. Părintele apasă „Copilul a scanat codul”, iar telefonul lui trece la tabloul părintelui.
5. La următoarele porniri, telefoanele asociate nu mai văd ecranul de asociere.

De ce apasă părintele un buton: deocamdată telefoanele nu comunică între ele (`InMemoryTransport` merge doar în același proces). Părintele nu are cum să afle singur că s-a scanat codul. Confirmarea automată vine odată cu releul.

## Ce conține codul QR

Un text de forma:

```
warren://pair?v=1&id=<pairId>&pk=<cheia publică a părintelui>
```

- `v`: versiunea formatului, acum `1`. Un cod cu altă versiune e refuzat.
- `id`: identificatorul perechii (`pairId` din `EncryptedEnvelope`). Îl generează părintele: un UUID aleator.
- `pk`: cheia publică a părintelui: 91 de bytes (P-256, codată X.509) în Base64 URL-safe, fără `=` la final (122 de caractere).

**Cheia publică.** Criptarea e gata, în `core:crypto`. În `app`, părintele generează cheile cu `WarrenKeys.generate()` și pune în cod `WarrenKeys.encodePublic(keys.public)`. Copilul verifică și reface cheia cu `WarrenKeys.decodePublic(bytes)`, care întoarce `null` pentru o cheie invalidă. Cheia privată a părintelui se salvează doar pe telefonul lui (`WarrenKeys.encodePrivate`) și nu apare niciodată în cod. Exemplul de folosire e în `app/.../SecureChannel.kt`.

## Ce fișiere se schimbă

| Fișier | Ce faci |
|---|---|
| `feature/pairing/.../PairingPayload.kt` (nou) | `data class PairingPayload(pairId: String, parentPublicKey: ByteArray)`, cu `encode(): String` și `decode(text: String): PairingPayload?`. `decode` întoarce `null` pentru orice cod greșit, nu aruncă excepții. **Kotlin pur, fără Android.** |
| `feature/pairing/src/test/.../PairingPayloadTest.kt` (nou) | Teste unitare. Lista e mai jos. |
| `feature/pairing/.../QrCode.kt` (nou) | Composable `QrCode(text: String)`: generează matricea cu ZXing și o desenează pe un `Canvas`, cu pătrate negre pe fundal alb. Trebuie să rămână alb-negru și în tema întunecată, altfel camera nu îl citește. |
| `feature/pairing/.../ParentPairingScreen.kt` (nou) | Afișează codul QR, instrucțiunea și butonul „Copilul a scanat codul”. |
| `feature/pairing/.../ChildPairingScreen.kt` (nou) | Butonul de scanare, apoi rezultatul: asociat sau „Codul nu e de la Warren, încearcă din nou”. |
| `feature/pairing/PairingScreen.kt` | Se șterge. E doar un ecran temporar. |
| `feature/pairing/build.gradle.kts` | Dependențele noi (mai jos) și `testImplementation(libs.junit)`. |
| `gradle/libs.versions.toml` | Versiunile dependențelor noi. |
| `core/data/.../SettingsStore.kt` | `pairId: String?` și `peerPublicKey: ByteArray?` (salvată ca Base64), plus `val isPaired get() = pairId != null`. |
| `app/.../MainActivity.kt` | Navigarea: rol → asociere (dacă `!isPaired`) → ecranul principal. |
| `feature/pairing/README.md` | Starea și cum se folosește. |

Ecranele **nu** citesc și nu scriu ele `SettingsStore`. Primesc ce au nevoie prin parametri și raportează prin callback-uri, ca ecranele din `feature:parent`:

```kotlin
@Composable fun ParentPairingScreen(payload: PairingPayload, onDone: () -> Unit)
@Composable fun ChildPairingScreen(onPaired: (PairingPayload) -> Unit)
```

Salvarea în `SettingsStore` și generarea `pairId` și a cheilor se fac în `app`. Odată salvate, `SecureChannel` trebuie să le folosească pe acestea în locul celor generate pentru demo (e un TODO acolo).

Partea cu **părintele** e simplă: generezi payload-ul o singură dată, îl salvezi, apoi îl afișezi. Dacă părintele închide aplicația și o deschide iar înainte să scaneze copilul, trebuie să vadă **același** cod.

## Dependențele noi

Pentru dependențe noi, CLAUDE.md cere aprobarea utilizatorului. Acestea două sunt propuse; confirmă-le înainte să începi.

- **`com.google.zxing:core:3.5.3`**: generează codul QR. E Java pur și nu are nevoie de permisiuni.
- **`com.google.android.gms:play-services-code-scanner:16.1.0`**: scanează codul. Folosește ecranul de scanare al Google Play Services, așa că **nu cere permisiunea pentru cameră** și nu avem de scris cod cu CameraX.

```kotlin
val scanner = GmsBarcodeScanning.getClient(
    context,
    GmsBarcodeScannerOptions.Builder().setBarcodeFormats(Barcode.FORMAT_QR_CODE).build(),
)
scanner.startScan()
    .addOnSuccessListener { barcode -> PairingPayload.decode(barcode.rawValue ?: "") }
    .addOnFailureListener { /* afișează eroarea */ }
```

La prima folosire, telefonul descarcă modulul de scanare din Play Services, deci are nevoie de internet. **Testează scanarea pe POCO înainte de prezentare**, nu în timpul ei.

## Plasa de siguranță pentru demo

În build-ul de debug (`BuildConfig.DEBUG`), adaugă pe ecranul copilului un buton „Demo: asociază fără cameră”. Butonul creează un payload de test și apelează `onPaired`. Dacă scanarea nu merge pe scenă (lumină proastă, Play Services, internet), demo-ul nu se blochează. Butonul `onSimulateSevereSignal` din `ChildHomeScreen` urmează același model.

## Testele unitare pentru `PairingPayload`

- `encode` urmat de `decode` dă înapoi aceleași date.
- Cheia are exact 122 de caractere în cod și nu conține `+`, `/` sau `=`.
- `decode` întoarce `null` pentru:
  - alt text (un link oarecare, text gol);
  - altă schemă (`https://...`);
  - `v=2`;
  - `id` lipsă sau gol;
  - `pk` care nu e Base64 valid;
  - `pk` care nu are exact 91 de bytes.

## Cum verifici că merge

1. `./gradlew test` și `./gradlew assembleDebug` trec.
2. Pornești emulatorul ca **părinte**: codul QR apare pe monitor.
3. Pe POCO, ca **copil**, scanezi codul **de pe monitor**. Așa testezi pe două „telefoane” fără al doilea telefon fizic.
4. Faci capturi pe ambele (comenzile sunt în CLAUDE.md) și le arăți utilizatorului.
5. Repornești aplicația pe ambele: ecranul de asociere nu mai apare.
6. `adb shell pm clear ro.warren` resetează totul, ca să poți încerca din nou.

## Ce NU intră în sarcina asta

- Releul și confirmarea automată pe telefonul părintelui.
- PIN-ul părintelui. E tot în primul pas din demo, dar e o sarcină separată, mică. Dacă îți rămâne timp, întreabă înainte să o începi.

## Unde se pot face conflicte

`MainActivity.kt` e atins și de alte branch-uri. Schimbă acolo doar blocul `when (role)` și funcția `RoleSelection`. Restul pune-l în `feature/pairing`.
