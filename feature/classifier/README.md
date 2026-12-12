# feature:classifier: clasificarea pe subiecte și risc

Implementează `Classifier`: `ContentItem` → `Classification` (subiecte, categorii de risc, severitate). Rulează doar pe telefonul copilului, fără rețea. Stare: **funcțional**.

## Cum funcționează

1. Textul postării (creator, descriere, sunet) e normalizat: litere mici, fără diacritice, fără punctuație. „Slăbește RAPID!!!” devine „slabeste rapid”.
2. Fiecare categorie de risc și fiecare subiect are o listă de termeni, în [`DefaultLexicon.kt`](src/main/kotlin/ro/warren/classifier/DefaultLexicon.kt).
3. Severitatea:
   - `SEVERE` pentru autovătămare: ecranul de criză și alerta imediată;
   - `WATCH` pentru orice alt risc: contează doar ca tendință, în detectarea derivei;
   - `NONE` altfel.

## Cum se scriu termenii

| Termen | Se potrivește cu | Nu se potrivește cu |
|---|---|---|
| `vreau sa mor` | „Vreau să mor”, „...vreau sa mor!!” | „vreau să mor**i**” |
| `slabi*` (rădăcină) | „slăbire”, „slăbit”, „slăbind” | „slab” |
| `what i eat in a day` | text, plus hashtag-ul `#whatieatinaday` | |
| `thinspo` (6+ litere) | `#thinspo`, `#thinspo2024` | |
| `lean` | „lean” | „clean” (doar cuvinte întregi) |

Pentru ce nu se poate scrie ca listă, cum sunt cifrele, categoria are tipare (`patterns`), de exemplu „sub 800 calorii” sau „500 kcal pe zi”.

## Reguli pentru listele de cuvinte

- Evită cuvintele scurte sau cu mai multe sensuri: „ana” e și nume, „post” e și postare, „iarba”, „slab”. Produc alarme false.
- Fiecare termen nou cu risc primește un test în [`KeywordClassifierTest.kt`](src/test/kotlin/ro/warren/classifier/KeywordClassifierTest.kt), iar fiecare capcană găsită primește un test în „cuvintele ambigue nu dau alarme false”.
- Testează: `./gradlew :feature:classifier:test`

## Limite cunoscute

- Nu înțelege contextul. O postare de prevenție despre autovătămare e tot `SEVERE`. Am ales asta intenționat: un ecran de ajutor arătat inutil costă mai puțin decât unul ratat.
- Algospeak-ul nou (cuvinte codate ca „unalive”) trebuie adăugat de mână, pe măsură ce apare.
