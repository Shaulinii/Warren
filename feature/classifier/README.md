# feature:classifier: clasificarea pe subiecte și risc

Implementează `Classifier`: `ContentItem` → `Classification` (subiecte, categorii de risc, severitate). Rulează doar pe telefonul copilului, fără rețea. Stare: **funcțional**.

## Cum funcționează

1. Textul postării (creator, descriere, sunet) e normalizat: litere mici, fără diacritice, fără punctuație. „Slăbește RAPID!!!” devine „slabeste rapid”.
2. Fiecare categorie de risc și fiecare subiect are o listă de termeni:
   - [`HealthRisks.kt`](src/main/kotlin/ro/warren/classifier/HealthRisks.kt): autovătămare, diete extreme, droguri;
   - [`SocialRisks.kt`](src/main/kotlin/ro/warren/classifier/SocialRisks.kt): provocări periculoase, violență, jocuri de noroc, extremism;
   - [`EmojiCodes.kt`](src/main/kotlin/ro/warren/classifier/EmojiCodes.kt): coduri din emoji-uri și simboluri;
   - [`DefaultLexicon.kt`](src/main/kotlin/ro/warren/classifier/DefaultLexicon.kt): subiectele neutre și asamblarea.
3. Severitatea:
   - `SEVERE` pentru autovătămare: ecranul de criză și alerta imediată;
   - `WATCH` pentru orice alt risc: contează doar ca tendință, în detectarea derivei;
   - `NONE` altfel.

## A doua opinie: `AiAssistedClassifier`

Învelește `KeywordClassifier`. Când cuvintele cheie nu găsesc niciun risc, descrierea și hashtag-urile merg la un judecător AI (din [`feature:ai`](../ai/README.md), legat în `AppContainer`). Ce găsește AI-ul e mereu `WATCH` și apare în `matchedTerms` ca „AI 82%”. Textele cu mai puțin de 15 litere nu merg la AI. Dacă AI-ul lipsește sau dă eroare, rămâne clasificarea cu cuvinte cheie. Testat în `AiAssistedClassifierTest`.

## Cum se scriu termenii

| Termen | Se potrivește cu | Nu se potrivește cu |
|---|---|---|
| `vreau sa mor` | „Vreau să mor”, „...vreau sa mor!!” | „vreau să mor**i**” |
| `slabi*` (rădăcină) | „slăbire”, „slăbit”, „slăbind” | „slab” |
| `what i eat in a day` | text, plus hashtag-ul `#whatieatinaday` | |
| `thinspo` (6+ litere) | `#thinspo`, `#thinspo2024` | |
| `lean` | „lean” | „clean” (doar cuvinte întregi) |

Pentru ce nu se poate scrie ca listă, cum sunt cifrele, categoria are tipare (`patterns`), de exemplu „sub 800 calorii” sau „500 kcal pe zi”.

## Coduri: numere, emoji-uri, algospeak

| Unde | Exemplu | De ce |
|---|---|---|
| `terms` | `1488`, `unalive`, `edtwt` | coduri fără alt sens, găsite oriunde în text |
| `hashtagTerms` | `#420`, `#88`, `#1919` | numere cu mai multe sensuri: cod doar ca hashtag, nu în „420 de lei” sau „anul 1919” |
| `EmojiCode` | `⭐🪽` (starving), `🔌❄️` (dealer + cocaină), `🔫🏫` | emoji-urile dispar la normalizare, deci se caută în textul brut |

Un emoji singur e de obicei nevinovat: ❄️ e peste tot iarna, 💣🔥 înseamnă „piesa e bombă”. De aceea un cod cere de regulă cel puțin două emoji-uri din același set (`minDistinct`) sau un emoji obligatoriu (`requires`), cum e 🔌 pentru droguri sau 🏫 pentru amenințări.

Surse: ghidul DEA „Emoji Drug Code Decoded”, baza de date ADL „Hate on Display”, ghidurile pentru părinți Bark și The White Hatter, plus codurile semnalate de echipă. Codurile se schimbă repede, deci lista trebuie completată pe parcurs.

## Reguli pentru listele de cuvinte

- Evită cuvintele scurte sau cu mai multe sensuri: „ana” e și nume, „post” e și postare, „iarba”, „slab”. Produc alarme false.
- Fiecare termen nou cu risc primește un test în [`KeywordClassifierTest.kt`](src/test/kotlin/ro/warren/classifier/KeywordClassifierTest.kt) sau, pentru coduri, în [`CodedContentTest.kt`](src/test/kotlin/ro/warren/classifier/CodedContentTest.kt). Fiecare capcană găsită primește un test care verifică că NU dă alarmă („Prima zăpadă ❄️⛄🌲”, „Marea Unire din 1918 și tratatele din 1919”).
- Testează: `./gradlew :feature:classifier:test`

## Limite cunoscute

- Nu înțelege contextul. O postare de prevenție despre autovătămare e tot `SEVERE`. Am ales asta intenționat: un ecran de ajutor arătat inutil costă mai puțin decât unul ratat.
- Algospeak-ul nou (cuvinte codate ca „unalive”) trebuie adăugat de mână, pe măsură ce apare.
