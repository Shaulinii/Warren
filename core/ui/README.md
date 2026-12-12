# core:ui: tema și componentele comune

`WarrenTheme` și `WarrenColors`, plus componente folosite de mai multe ecrane, cum sunt `PlaceholderScreen` și `PinPad` (tastatura pentru PIN, folosită și de părinte, și pe telefonul copilului). Culorile se schimbă doar aici.

Paleta vine din identitatea vizuală cu Kit: fundal ovăz, verde-salvie, verde închis pentru titluri și butoane, corai pal în loc de roșu aprins. Colțurile sunt rotunde (`WarrenShapes`).

**Kit, mascota** (`kit/`), desenat direct în Compose, fără imagini și fără biblioteci în plus:

- `Kit(mood, size)` desenează iepurașul. Clipește, respiră, se uită după deget și sare când e atins. Are cinci stări (`KitMood`): `Calm`, `Happy`, `Curious`, `Sleepy` și `Concerned`. Niciuna nu e supărată sau speriată.
- Ca să se uite după deget, ecranul pune `Modifier.kitGazeSource(gaze)` pe elementul rădăcină și oferă `LocalKitGaze`. Atingerile nu sunt consumate.
- `KitDrawing.kt` are formele, în coordonatele SVG-ului original (200 × 250).

`ContentLabels.kt` are numele în română ale subiectelor (`Topic.label`) și ale platformelor (`Platform.label`), folosite și de părinte, și de copil.
