# core:ui: tema și componentele comune

`WarrenTheme` și `WarrenColors`, plus componente folosite de mai multe ecrane, cum sunt `PlaceholderScreen` și `PinPad` (tastatura pentru PIN, folosită și de părinte, și pe telefonul copilului). Culorile se schimbă doar aici. `WarrenTheme` folosește aceeași paletă caldă ca „Lumea lui Kit” (fundal însorit, carduri de hârtie caldă, cer, mentă), cu verdele Warren pentru butoane și caisă închisă pentru atenție. E mereu luminoasă, ca aplicația să arate la fel pe orice telefon. `WarrenBackground` pune fundalul cu cerculețe (`KidBackdrop`) sub toate ecranele, la orice vârstă și la părinte. `PlayfulScreens` (`ScreenTransition.kt`) e trecerea jucăușă dintre ecrane, aceeași peste tot: noul ecran sare din mic, cu un arc elastic și fade; înapoi face invers, ca un zoom-out.

Paleta vine din identitatea vizuală cu Kit: fundal ovăz, verde-salvie, verde închis pentru titluri și butoane, corai pal în loc de roșu aprins. Colțurile sunt rotunde (`WarrenShapes`).

**Kit, mascota** (`kit/`), desenat direct în Compose, fără imagini și fără biblioteci în plus:

- `Kit(mood, size)` desenează iepurașul. Clipește, respiră, se uită după deget și sare când e atins. Are cinci stări (`KitMood`): `Calm`, `Happy`, `Curious`, `Sleepy` și `Concerned`. Niciuna nu e supărată sau speriată.
- Ca să se uite după deget, ecranul pune `Modifier.kitGazeSource(gaze)` pe elementul rădăcină și oferă `LocalKitGaze`. Atingerile nu sunt consumate.
- `KitDrawing.kt` are formele, în coordonatele SVG-ului original (200 × 250).

`KidTheme` (`KidColors`, `KidType.kt`) e tema caldă pentru „Lumea lui Kit”, designul copiilor sub 11 ani: culori de caisă, cer și soare, colțuri foarte rotunde, doar luminoasă. Fontul e Nunito (rotunjit, licență OFL în `NUNITO_OFL.txt`, fișierele în `res/font`), doar aici; restul aplicației păstrează fontul sistemului. `KidComponents.kt` are butonul „jucărie” `ChunkyButton` (muchie mai închisă dedesubt, coboară, se strânge și vibrează la atingere), forma balonului lui Kit (`speechBubbleShape`) și fundalul cu bule moi (`KidBackdrop`). `MoodFace` desenează cele cinci fețe pentru starea zilei, iar `KidIcons.kt` iconițele (inimă, discuție, carte, lacăt, telefon, bifă, X), ca să nu folosim emoji în butoane și etichete. Ideile vin din ghidurile pentru aplicații de copii: puține butoane, mari, cu iconiță, și un răspuns vizibil la fiecare atingere.

`ContentLabels.kt` are numele în română ale subiectelor (`Topic.label`) și ale platformelor (`Platform.label`), folosite și de părinte, și de copil.
