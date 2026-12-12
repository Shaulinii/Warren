# Warren: instrucțiuni pentru Claude

Warren e o aplicație Android care observă deriva feed-ului unui copil pe TikTok și YouTube și îl anunță pe părinte, fără ca datele brute să plece de pe telefonul copilului. Ce face produsul e descris în [README.md](README.md).

**Context:** proiect de hackathon, prezentat în seara de 2026-12-12. Orice decizie se judecă după întrebarea: *ajută scenariul de demo să meargă sigur?*

## Fluxul de lucru pentru ORICE modificare

Nu sări pași și nu începe să scrii cod înainte de pasul 2.

1. **Analizăm.** Citește modulul afectat și README-ul lui. Spune în câteva rânduri ce module se schimbă, ce contracte din `core:model` sunt atinse și ce poate strica.
2. **Verificăm dacă se poate.** Estimează cât durează și ce risc are pentru demo. Dacă modificarea schimbă un contract din `core:model`, adaugă o dependență nouă sau durează mai mult de ~45 de minute, **întreabă utilizatorul înainte**. Dacă nu ajută scenariul de demo, spune asta.
3. **Implementăm.** Lucrăm în modulul potrivit, pe branch-ul lui, respectând regulile de modularitate de mai jos.
4. **Testăm automat.** Rulăm `./gradlew test` și `./gradlew assembleDebug`. Logica nouă din modulele Kotlin pure primește teste unitare.
5. **Verificăm vizual împreună.** Instalăm pe telefon, facem o captură de ecran și i-o arătăm utilizatorului. Comenzile sunt mai jos. **Utilizatorul confirmă că arată și merge cum trebuie.** Fără confirmarea lui, modificarea nu e gata.
6. **Commit.** Facem commit pe branch după confirmare. Push și PR doar când utilizatorul cere.

## Regulile de modularitate

Scopul: proiectul trebuie să poată fi explicat modul cu modul și să poată fi lucrat de mai mulți oameni deodată, fără conflicte.

- **`core:model` e contractul.** Conține doar tipuri de date și interfețe, fără logică grea și fără Android. Orice comunicare între module trece prin el.
- **Un modul `feature:*` sau `collector:*` depinde doar de `core:*`, niciodată de alt `feature:*` sau `collector:*`.** Singura excepție: parserele de platformă (`collector:tiktok`, `collector:youtube`, ...) pot depinde de `collector:common`, unealta lor comună de extragere.
- **`app` e singurul care le vede pe toate.** Implementările se aleg în `app/.../AppContainer.kt`. Ca să înlocuiești o piesă, schimbi o linie acolo.
- **Ce poate fi Kotlin pur, rămâne Kotlin pur:** parserele, clasificatorul, analiza, transportul, demo-ul. Se testează pe calculator, fără telefon.
- **Un fișier, o responsabilitate.** Dacă un fișier trece de ~200 de linii, îl împarți.
- **Fiecare modul are un `README.md`** cu rolul lui, contractul pe care îl implementează și starea lui. Când schimbi ce face un modul, actualizează-i README-ul.
- Nu introduce framework-uri de injecție (Hilt, Koin). Legarea manuală din `AppContainer` e mai ușor de explicat.

## Regulile de confidențialitate (nu se negociază)

- Fără capturi de ecran, fără procesare de imagine sau video, fără citirea mesajelor.
- Postările (`ContentItem`) nu părăsesc telefonul copilului. Spre părinte pleacă doar `ParentMessage`: categorii și cifre.
- Tot ce pleacă de pe telefon trece prin `E2eCipher`. Serverul vede doar `EncryptedEnvelope`.
- Copilului nu i se arată alertele în timp real. Ecranul de criză apare la semnale grave, indiferent de setări.
- Aplicația rămâne vizibilă pe telefonul copilului. Nu o ascundem.

## Structura

```
app/                    leagă modulele (AppContainer), navigație
core/model              contractele: tipuri de date + interfețe            Kotlin pur
core/data               Room + setări (rol, PIN, vârstă, vizibilitate)
core/crypto             E2eCipher
core/ui                 tema și componentele comune
collector/service       AccessibilityService → ScreenNode → parser
collector/common        FieldLocator, ScreenRule, LayoutParser (Gabone)    Kotlin pur
collector/tiktok        TikTokLayout + TikTokParser        (Gabone)        Kotlin pur
collector/youtube       YouTubeLayout + YouTubeShortsParser (Gabone)       Kotlin pur
collector/instagram     InstagramLayout + InstagramReelsParser (Gabone)    Kotlin pur
feature/classifier      KeywordClassifier, AiAssistedClassifier            Kotlin pur
feature/ai              modelul AI de pe telefon (MediaPipe, opțional)
feature/analysis        ContentPipeline, SustainedDriftDetector            Kotlin pur
feature/transport       InMemoryTransport, RelayTransport                  Kotlin pur
feature/demo            DemoHistoryGenerator                               Kotlin pur
feature/pairing         asocierea prin QR
feature/parent          ecranele părintelui
feature/child           ecranele copilului, ecranul de criză
server/relay            releul HTTP: mută doar plicuri criptate            Kotlin pur
browser-extension       planificat
```

Drumul datelor pe telefonul copilului:
`WarrenAccessibilityService` → `ScreenNode` → `PlatformParser` → `ContentItem` → `ContentPipeline` (clasificare → `ContentRepository`) → semnal grav sau, o dată pe zi, `DriftDetector` → `ParentMessage` → `E2eCipher` → `AlertTransport`.

## Comenzi

`adb` nu e în PATH. Folosește calea completă:
`/c/Users/acero/AppData/Local/Android/Sdk/platform-tools/adb.exe` (în Bash).

```bash
./gradlew assembleDebug                         # build
./gradlew test                                  # toate testele unitare
./gradlew :collector:tiktok:test                # testele unui singur modul
./gradlew installDebug                          # instalează pe telefonul conectat
adb shell am start -n ro.warren/ro.warren.app.MainActivity
adb exec-out screencap -p > "$SCRATCH/screen.png"   # captură, apoi o citești cu Read și o arăți utilizatorului
adb logcat -s WarrenCollector WarrenTree Warren     # ce citește serviciul de pe ecran
adb shell pm clear ro.warren                    # resetează aplicația (alegi din nou rolul)
```

Capturile de ecran se salvează în directorul scratchpad al sesiunii, nu în repo.

## Setup-ul pentru demo (dispozitive și releu)

- **Părinte:** emulatorul `Pixel_8` (`emulator-5554`), pornit cu `emulator -avd Pixel_8 -no-snapshot-save -no-boot-anim`.
- **Copil sub 11 („Lumea lui Kit”):** POCO (`a82b32b0`), prin USB.
- **Copil 11+ (designul calm):** Samsung S23 Ultra (`R5CW108ARCA`), prin USB.
- **Releul:** `./gradlew :server:relay:run --console=plain -q`, pe portul 8787. Fiecare dispozitiv are nevoie de `adb -s <id> reverse tcp:8787 tcp:8787`, refăcut după fiecare reconectare a cablului.
- După `am force-stop` sau o reinstalare, colectarea se oprește. Pe telefonul copilului, se repornește cu:
  ```bash
  adb -s <id> shell settings put secure enabled_accessibility_services ro.warren/ro.warren.collector.WarrenAccessibilityService
  adb -s <id> shell settings put secure accessibility_enabled 1
  ```
- Vârsta copilului se alege la QR, pe telefonul părintelui. Ea decide designul: sub 11 sau 11+. Pe copil se vede în `shared_prefs/warren_settings.xml` (`child_age`): `adb shell run-as ro.warren cat shared_prefs/warren_settings.xml`.
- În Git Bash, `export MSYS_NO_PATHCONV=1` înainte de comenzile `adb shell` cu căi, altfel `/sdcard/...` se strică.
- Resetare completă: `adb -s <id> uninstall ro.warren`, apoi `./gradlew installDebug` (instalează pe toate dispozitivele conectate), apoi asocierea din nou.
- Testele complete: `./gradlew :core:model:test :feature:classifier:test :feature:analysis:test :feature:demo:test :feature:transport:test :server:relay:test testDebugUnitTest`.

## Git

- `main` trebuie să fie mereu bun de prezentat.
- Lucrăm câte un branch pe modul sau pe funcționalitate, de exemplu `feature/classifier`, `collector/tiktok`, apoi PR în `main`.
- Commit-uri mici, cu mesaje în engleză, la imperativ.

## Limba

- Codul, numele de clase și funcții și mesajele de commit sunt în engleză.
- Comentariile, README-urile și textele din interfață sunt în română.

## Prioritățile pentru hackathon

Scenariul de demo, în ordine:
1. Alegerea rolului, PIN-ul și asocierea prin QR.
2. Copilul derulează TikTok, iar postările apar citite și clasificate.
3. Modul demo generează 14 zile de istoric cu derivă spre `BODY_IMAGE`.
4. Părintele primește alerta de derivă, cu graficul și ghidul de conversație.
5. Un semnal grav deschide ecranul de criză.
6. Arătăm că serverul vede doar date criptate.

Ce nu e în scenariu (extensia de browser, releul real) rămâne planificat până când scenariul merge cap-coadă. **Cu o oră înainte de prezentare nu mai adăugăm funcționalități, doar reparăm.**
