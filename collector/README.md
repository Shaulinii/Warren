# collector: citirea ecranului

Aici e tot ce citește ce vede copilul pe ecran. E împărțit în două părți care nu se cunosc între ele:

| Modul | Ce face | Cine |
|---|---|---|
| [`service`](service/) | `AccessibilityService`: prinde evenimentele de ecran, face o copie text a ecranului (`ScreenNode`) și o dă parserului potrivit | echipa de bază |
| [`common`](common/) | unealta comună de extragere: locatori, reguli de ecran, curățarea textului, `LayoutParser` | **Gabone** |
| [`tiktok`](tiktok/) | `TikTokParser`: transformă un ecran TikTok într-o postare | **Gabone** |
| [`youtube`](youtube/) | `YouTubeShortsParser`: transformă un ecran YouTube Shorts într-o postare | **Gabone** |
| [`instagram`](instagram/) | `InstagramReelsParser`: transformă un ecran Instagram Reels într-o postare | **Gabone** |

## Cum curg datele

```
 Ecranul telefonului
        │  evenimente de accesibilitate
        ▼
 WarrenAccessibilityService        (collector/service)
   ├─ așteaptă să se oprească derularea
   ├─ ScreenSnapshot: AccessibilityNodeInfo → ScreenNode (doar text, doar noduri vizibile)
   ├─ alege parserul după numele pachetului (PlatformParser.packageNames)
   ▼
 PlatformParser.parse(screen, seenAtMillis)      ← AICI lucrează Gabone
   ▼
 ContentItem  (sau null dacă ecranul nu e un video)
   ▼
 serviciul elimină repetările aceluiași video
   ▼
 CollectorHost.contentSink → ContentPipeline   (clasificare, salvare)
```

## De ce e împărțit așa

- **Parserele sunt Kotlin pur.** Nu văd `AccessibilityNodeInfo` și nici Android. Primesc un `ScreenNode`, adică un arbore de date simplu. Pot fi scrise și testate pe calculator, cu arbori construiți de mână.
- **Logica de citire e scrisă o singură dată,** în [`common`](common/). Un parser de platformă descrie doar ce e specific platformei: ce ecrane citim, unde sunt câmpurile, ce zgomot curățăm. Parserele pot depinde de `common`, dar nu unul de altul.
- **Serviciul nu știe de TikTok sau YouTube.** Primește lista de parsere de la aplicație, prin `CollectorHost`. O platformă nouă înseamnă un modul nou, fără nicio modificare în serviciu.
- **Când TikTok își schimbă interfața,** se strică un singur fișier, iar testele lui arată exact ce.

## Cum vezi ce citește serviciul

Pe un build de debug, serviciul scrie în logcat arborele fiecărui ecran citit:

```bash
adb logcat -s WarrenTree        # arborele ecranului, pentru scrierea parserului
adb logcat -s WarrenCollector   # postările găsite de parser
```

Un rând din arbore arată așa:

```
FrameLayout id=root
  TextView id=title text="@fit.ana"
  TextView id=desc text="Ziua 3 de post #slabire #fyp"
```

## Adăugarea unei platforme noi

1. Creezi un modul nou, `collector/<platforma>`, copiind structura din `collector/tiktok`: un `<Platforma>Layout` cu ID-urile și tiparele, plus un parser care extinde `LayoutParser`.
2. Îl incluzi în `settings.gradle.kts` și ca dependență în `app/build.gradle.kts`.
3. Adaugi parserul în lista `parsers` din `app/.../AppContainer.kt`.
4. Adaugi pachetul aplicației în `collector/service/src/main/res/xml/warren_accessibility.xml`. Altfel serviciul nu primește evenimente de la ea.
