# collector:tiktok

**Responsabil: Gabone** · branch: `collector/tiktok` · stare: **funcțional, verificat pe telefon**

## Cum e construit

| Fișier | Ce conține |
|---|---|
| [`TikTokLayout.kt`](src/main/kotlin/ro/warren/collector/tiktok/TikTokLayout.kt) | tot ce e specific TikTok: ce ecrane citim, ID-urile, textele căutate. **Când TikTok face un update, aici se repară.** |
| [`TikTokParser.kt`](src/main/kotlin/ro/warren/collector/tiktok/TikTokParser.kt) | parserul propriu-zis: un `LayoutParser` din [`collector:common`](../common/) cu layout-ul de mai sus |
| [`TikTokParserTest.kt`](src/test/kotlin/ro/warren/collector/tiktok/TikTokParserTest.kt) | teste pe arbori copiați după ecrane reale |

Transformă ce e pe ecran în TikTok într-o postare (`ContentItem`). Citim creatorul, descrierea, hashtag-urile și sunetul. Nu citim imaginea, video-ul, comentariile sau mesajele.

## Ce ai de făcut, pe scurt

Implementezi o singură funcție, în [`TikTokParser.kt`](src/main/kotlin/ro/warren/collector/tiktok/TikTokParser.kt):

```kotlin
fun parse(screen: ScreenNode, seenAtMillis: Long): ContentItem?
```

Parserul e deja legat de aplicație, în `AppContainer`. Nu trebuie să atingi niciun alt modul.

## Cum se leagă de restul aplicației

```
WarrenAccessibilityService ──ScreenNode──► TikTokParser.parse() ──ContentItem──► ContentPipeline
      (nu e treaba ta)                         (treaba ta)                         (nu e treaba ta)
```

Contractul e interfața `PlatformParser` din [`core/model/.../Collector.kt`](../../core/model/src/main/kotlin/ro/warren/model/Collector.kt). E singura legătură dintre modulul tău și restul aplicației.

### Ce primești: `ScreenNode`

Un arbore care copiază ecranul, doar cu text și structură. Conține **numai nodurile vizibile**. Serviciul le scoate deja pe cele ale video-urilor de dinainte și de după cel curent.

| Câmp | Exemplu |
|---|---|
| `viewId` | `com.zhiliaoapp.musically:id/desc` (poate lipsi) |
| `className` | `android.widget.TextView` |
| `text` | `Ziua 3 de post #slabire #fyp` |
| `contentDescription` | textul pentru cititorul de ecran, uneori singurul text disponibil |
| `children` | nodurile copil |

Funcții ajutătoare: `screen.walk()` parcurge tot arborele, `screen.findById(":id/desc")` găsește un nod după sfârșitul ID-ului, iar `node.visibleText` dă `text` sau, dacă lipsește, `contentDescription`.

### Ce întorci: `ContentItem` sau `null`

| Câmp | Ce pui |
|---|---|
| `platform` | `Platform.TIKTOK` |
| `creator` | `@numele` creatorului |
| `description` | descrierea **fără** hashtag-uri: `Hashtags.strip(text)` |
| `hashtags` | `Hashtags.extract(text)` dă lista cu litere mici, fără `#` |
| `sound` | numele sunetului, dacă apare, altfel `null` |
| `seenAtMillis` | copiezi parametrul primit |

**Întorci `null`** când ecranul nu e un video din feed: căutare, profil, mesaje, comentarii deschise, live, reclamă, ecran de încărcare. Dacă nu ești sigur, tot `null`. O postare pierdută costă mai puțin decât una greșită.

### Reguli

- **Nu arunci excepții.** Dacă ceva lipsește, întorci `null`. Serviciul oricum prinde excepțiile, dar atunci pierdem postarea.
- **E rapid.** `parse` rulează la fiecare derulare. Fără rețea, fără fișiere, fără `Thread.sleep`.
- **Doar Kotlin pur.** Modulul nu are acces la Android și așa trebuie să rămână.
- **Nu elimini duplicatele.** Serviciul trimite același video o singură dată, iar baza de date respinge oricum repetările.
- **Pachetele:** `com.zhiliaoapp.musically` și `com.ss.android.ugc.trill` sunt deja în `packageNames` și în configurația serviciului. Dacă găsești alt pachet de TikTok, adaugă-l în ambele locuri (vezi [collector/README.md](../README.md)).

## Cum lucrezi

1. **Vezi arborele real.** Instalează aplicația pe un telefon cu TikTok, alege „E telefonul copilului”, pornește Warren din setările de accesibilitate, apoi:
   ```bash
   adb logcat -s WarrenTree
   ```
   Derulează câteva video-uri în TikTok și vei vedea arborele fiecărui ecran.
2. **Copiază 2–3 arbori reali în teste.** Un video normal, unul fără descriere și un ecran care nu e video, de exemplu căutarea. Transformă-i în `ScreenNode(...)` în [`TikTokParserTest.kt`](src/test/kotlin/ro/warren/collector/tiktok/TikTokParserTest.kt). Testul-exemplu de acolo folosește ID-uri inventate: înlocuiește-le și scoate `@Ignore`.
3. **Implementează până trec testele:**
   ```bash
   ./gradlew :collector:tiktok:test
   ```
4. **Verifică pe telefon** că apar postările corecte:
   ```bash
   adb logcat -s WarrenCollector
   ```

**Sfat:** ID-urile din TikTok se pot schimba de la o versiune la alta, iar unele pot fi ascunse. Dacă nu te poți baza pe ele, caută după conținut: textul care începe cu `@` e creatorul, textul cu `#` e descrierea. Dacă folosești ID-uri, păstrează și varianta după conținut, ca rezervă.

## Gata înseamnă

- [ ] Testele cu arbori reali trec: video normal, video fără descriere, ecran care nu e video.
- [ ] Pe telefon, `WarrenCollector` arată creatorul, descrierea și hashtag-urile corecte pentru 10 video-uri la rând.
- [ ] Ecranele care nu sunt video nu produc postări.
- [ ] README-ul ăsta are trecute ce ID-uri sau tipare ai folosit și pe ce versiune de TikTok le-ai testat.
- [ ] PR din `collector/tiktok` în `main`.

## Note despre versiunea TikTok testată

Testat pe TikTok din decembrie 2026, Pixel 7 Pro, telefon în engleză.

| Câmp | Varianta principală | Rezervă |
|---|---|---|
| e video din feed? | există `:id/desc` sau un buton „Like video…” | — |
| zona video-ului curent | cea mai mică zonă cu `:id/desc` și butonul „Like video…” (pagina `view_rootview`) | cu `:id/title` în loc de `:id/desc` |
| creator | textul din `:id/title` | „<nume> profile” din `:id/user_avatar` |
| descriere + hashtag-uri | textul din `:id/desc` | — |
| sunet | descrierea care începe cu „Sound: ” | — |

Ecrane sărite: LIVE (`:id/tv_live_title`, `:id/tv_live_nickname`) și reclamele (un text „Sponsored”).

Cazuri speciale:
- `:id/title` e numele afișat al creatorului, nu `@username`. Poate fi și doar un emoji.
- Descrierea poate avea la final „See translation” sau „… more”, cu caractere invizibile (U+2060) între ele. `TextCleaner` le scoate.
- În timpul derulării, `ViewPager`-ul are două pagini `view_rootview` vizibile. Din pagina vecină se vede uneori doar discul de muzică („Sound: …”). De aceea câmpurile se citesc doar din pagina video-ului curent.
- Verificat pe telefon: căutarea, profilurile și camerele LIVE nu produc postări, iar același video nu apare de două ori la rând. Un video revăzut mai târziu apare din nou în log; baza de date îl respinge după amprentă.
- ID-urile scurte (`ggb`, `psc`, `exn`...) sunt obfuscate și se schimbă între versiuni, așa că nu ne bazăm pe ele.
- Textele în română („Apreciază videoclipul”, „Sunet: ”) sunt presupuse, nu verificate. Pe un telefon în română, verifică-le cu `adb logcat -s WarrenTree`.
