# collector:youtube

**Responsabil: Gabone** · branch: `collector/youtube` · stare: **funcțional, verificat pe telefon** (doar Shorts)

## Cum e construit

| Fișier | Ce conține |
|---|---|
| [`YouTubeLayout.kt`](src/main/kotlin/ro/warren/collector/youtube/YouTubeLayout.kt) | tot ce e specific YouTube: cum recunoaștem ecranul de Shorts și unde sunt câmpurile. **Când YouTube face un update, aici se repară.** |
| [`YouTubeShortsParser.kt`](src/main/kotlin/ro/warren/collector/youtube/YouTubeShortsParser.kt) | parserul: un `LayoutParser` din [`collector:common`](../common/) cu layout-ul de mai sus |
| [`YouTubeShortsParserTest.kt`](src/test/kotlin/ro/warren/collector/youtube/YouTubeShortsParserTest.kt) | teste pe arbori copiați după ecrane reale |

Transformă un ecran **YouTube Shorts** într-o postare (`ContentItem`). Video-urile lungi, pagina principală și căutarea nu ne interesează deocamdată.

Modulul funcționează exact ca [`collector:tiktok`](../tiktok/README.md): același contract, aceleași reguli, același mod de lucru. Mai jos sunt doar diferențele.

## Ce ai de făcut, pe scurt

Implementezi o singură funcție, în [`YouTubeShortsParser.kt`](src/main/kotlin/ro/warren/collector/youtube/YouTubeShortsParser.kt):

```kotlin
fun parse(screen: ScreenNode, seenAtMillis: Long): ContentItem?
```

Parserul e deja legat de aplicație, în `AppContainer`. Nu trebuie să atingi niciun alt modul.

## Cum se leagă de restul aplicației

```
WarrenAccessibilityService ──ScreenNode──► YouTubeShortsParser.parse() ──ContentItem──► ContentPipeline
      (nu e treaba ta)                            (treaba ta)                             (nu e treaba ta)
```

Contractul e `PlatformParser` din [`core/model/.../Collector.kt`](../../core/model/src/main/kotlin/ro/warren/model/Collector.kt). Ce primești (`ScreenNode`) și ce întorci (`ContentItem`) e descris în detaliu în [README-ul TikTok](../tiktok/README.md#cum-se-leagă-de-restul-aplicației).

## Ce e diferit față de TikTok

- **Aceeași aplicație are multe ecrane.** Pachetul `com.google.android.youtube` acoperă tot YouTube-ul, deci serviciul îți trimite și pagina principală, căutarea, video-urile lungi și setările. **Primul lucru pe care îl face parserul e să recunoască ecranul de Shorts.** Pe orice alt ecran întoarce `null`. Testul `pagina principala YouTube nu e un Short` verifică exact asta.
- **Câmpurile:**
  - `creator`: numele canalului (`@canal`)
  - `description`: titlul Short-ului, fără hashtag-uri
  - `hashtags`: din titlu, cu `Hashtags.extract`
  - `sound`: melodia, dacă Short-ul o afișează, altfel `null`
  - `platform`: `Platform.YOUTUBE`
- **Reclamele** apar și ele ca Shorts. Dacă le poți recunoaște, de exemplu după textul „Sponsorizat” sau „Ad”, întoarce `null`.

## Cum lucrezi

La fel ca la TikTok:

```bash
adb logcat -s WarrenTree           # deschide YouTube → Shorts și derulează
./gradlew :collector:youtube:test  # testele tale
adb logcat -s WarrenCollector      # verificarea pe telefon
```

În [`YouTubeShortsParserTest.kt`](src/test/kotlin/ro/warren/collector/youtube/YouTubeShortsParserTest.kt) sunt două teste-exemplu cu ID-uri inventate. Înlocuiește-le cu arbori reali și scoate `@Ignore`.

## Gata înseamnă

- [ ] Testele cu arbori reali trec: Short normal, Short fără hashtag-uri, pagina principală, un video lung.
- [ ] Pe telefon, `WarrenCollector` arată corect 10 Shorts la rând.
- [ ] Pagina principală, căutarea și video-urile lungi nu produc postări.
- [ ] README-ul ăsta are trecute ce ID-uri sau tipare ai folosit și pe ce versiune de YouTube le-ai testat.
- [ ] PR din `collector/youtube` în `main`.

## Note despre versiunea YouTube testată

Testat pe YouTube ReVanced (`app.revanced.android.youtube`), decembrie 2026, Pixel 7 Pro, telefon în engleză. YouTube-ul oficial (`com.google.android.youtube`) are aceeași interfață și e în listă, dar nu a fost verificat separat.

În Shorts, creatorul și titlul **nu au ID-uri**: sunt noduri `ViewGroup` cu text. Le recunoaștem după formă și poziție.

| Câmp | Cum îl găsim |
|---|---|
| e ecran de Shorts? | există `:id/reel_watch_fragment_root` și un buton „like this video…” |
| zona Short-ului curent | cea mai mică zonă cu `@canal` și butonul de like |
| creator | singurul text de forma `@canal`, fără spații |
| titlu + hashtag-uri | primul text de după creator. Căutarea se oprește la sugestia „Search "…"” sau la butonul de like. |
| sunet | lipsește: Shorts arată doar „See more videos using this sound” |

Ecrane care nu produc postări: pagina principală și căutarea (n-au containerul `reel_`), video-urile lungi (au like, dar n-au containerul; canalul apare ca „@canal Official Artist Channel”), reclamele (un text „Sponsored”), Short-ul încă neîncărcat (n-are text).

Cazuri speciale:
- Titlul poate avea la final un zero-width space (U+200B) după hashtag. `TextCleaner` îl scoate.
- Sub titlu pot apărea un produs („Shop”) și un video recomandat. Nu le citim, pentru că ne oprim la sugestia de căutare.
- Textele în română („apreciază acest videoclip”, „Caută „…””) sunt presupuse, nu verificate.
- Video-urile lungi nu sunt citite deocamdată. Ar avea nevoie de un al doilea layout.
