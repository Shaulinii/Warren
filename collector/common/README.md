# collector:common: unealta comună de extragere

Piesele din care se construiește orice parser de platformă. Kotlin pur, fără Android.

Un parser are de rezolvat mereu aceleași trei probleme: **e ecranul un video din feed?**, **unde sunt câmpurile?** și **ce zgomot trebuie curățat?** Modulul ăsta le rezolvă o singură dată, iar fiecare platformă descrie doar ce e specific ei.

## Piesele

| Piesă | Ce face |
|---|---|
| `FieldLocator` | găsește un câmp pe ecran. Se combină cu `or`: dacă prima variantă nu găsește nimic, se încearcă următoarea. |
| `IdLocator` | după ID: `IdLocator(":id/desc")` |
| `PrefixLocator` | după un prefix cunoscut: `PrefixLocator("Sound: ")` întoarce ce urmează după „Sound: ” |
| `PatternLocator` | după un tipar, eventual doar într-un anumit nod: `PatternLocator(Regex("^(.+) profile$"), idSuffix = ":id/user_avatar")` |
| `TextInsideLocator` | primul text din interiorul unui nod cu ID, pentru containerele care țin textul într-un copil fără ID |
| `FollowingTextLocator` | primul text de după un nod-ancoră, pentru interfețele fără ID-uri. Exemplu: titlul unui Short e primul text de după „@canal”. |
| `NodeMatcher` / `NodeMatchers` | spune dacă un singur nod are o proprietate: `idEndsWith`, `textStartsWith`, `textMatches`. Piesa de bază pentru regulile de ecran și pentru zone. |
| `ScreenRule` / `ScreenRules` | recunoaște ecranele: `hasId`, `hasText`, `hasTextStartingWith`, `hasNode`, combinate cu `allOf`, `anyOf`, `not` |
| `PostScope` / `AnchoredScope` | alege partea din ecran care ține de postarea curentă. În timpul derulării se văd două video-uri deodată, iar fără asta am amesteca câmpurile lor. |
| `TextCleaner` | scoate „See translation”, „… more”, caracterele invizibile și spațiile în plus |
| `ParserLayout` | tot ce e specific unei platforme: ce ecrane citim, zona postării curente, ce postări sărim (`skipPost`, verificat doar în zona postării) și unde sunt câmpurile |
| `LayoutParser` | un `PlatformParser` construit dintr-un `ParserLayout`. Separă descrierea de hashtag-uri și nu aruncă excepții. |

## Cum arată un parser

```kotlin
internal object TikTokLayout {
    val layout = ParserLayout(
        isFeedPost = allOf(hasId(":id/desc"), not(hasId(":id/tv_live_title"))),
        postScope = AnchoredScope(listOf(idEndsWith(":id/desc")), companion = textStartsWith("Like video")),
        creator = IdLocator(":id/title") or PatternLocator(Regex("^(.+) profile$"), ":id/user_avatar"),
        description = IdLocator(":id/desc"),
        sound = PrefixLocator("Sound: "),
    )
}

class TikTokParser : LayoutParser(Platform.TIKTOK, setOf("com.zhiliaoapp.musically"), TikTokLayout.layout)
```

Când platforma își schimbă interfața, se modifică doar layout-ul ei. O platformă nouă înseamnă de obicei doar un layout nou. Dacă o platformă are nevoie de ceva ce layout-ul nu poate descrie, își implementează direct `PlatformParser` și folosește din modul doar piesele de care are nevoie.

## Reguli

- Depinde doar de `core:model`. Parserele de platformă (`collector:tiktok`, `collector:youtube`, ...) pot depinde de el.
- Nimic specific unei platforme nu intră aici. Dacă o piesă e folosită de o singură platformă, rămâne în modulul acelei platforme.

Stare: **funcțional**, cu teste unitare (`./gradlew :collector:common:test`).
