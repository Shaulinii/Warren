# feature:analysis: drumul postărilor și detectarea derivei

## `ContentPipeline`: funcțional

Primește postările de la serviciul de colectare, le clasifică, le salvează (fără duplicate) și reacționează imediat la semnalele grave.

## Rezumatele zilnice

`DailySummaries` grupează postările pe zile și le trece prin `FeedStats` din `core:model`. Pe lângă categorii, fiecare zi are acum platformele, câte postări au fost văzute după ora 22 și varietatea feed-ului (0 = un singur subiect, 1 = de toate). Varietatea folosește subiectul principal al postării: categoria de risc dacă există, altfel subiectele obișnuite.

## `SustainedDriftDetector`: funcțional

Implementează `DriftDetector`. Alertează doar la o schimbare **susținută** a feed-ului, nu la un video sau o zi izolată.

1. **Tiparul de referință** e procentul mediu al fiecărei categorii de risc în primele 5 zile cu date suficiente.
2. **O zi e „peste tipar”** pentru o categorie dacă procentul ei:
   - a crescut cu cel puțin **10 puncte procentuale** față de referință, **și**
   - e cel puțin **dublu** față de referință. Asta protejează copiii care au deja un procent mare, de exemplu cei pasionați de fitness.
3. **Alerta** apare când ultimele **3 zile** cu date sunt toate peste tipar. Dacă deriva s-a oprit, alerta nu mai apare.
4. **Zilele cu mai puțin de 15 postări** sunt ignorate: nu se numără, dar nici nu rup șirul.

Exemplu, cu procentul BODY_IMAGE pe zi:

```
zilele 1–5 (tipar):  2%  3%  2%  4%  3%   → referință 2,8%
zilele 6–9:          5%  20% 25% 30%       → alertă: 3 zile, 25% în medie față de 2,8%
```

Toate pragurile sunt în [`DriftConfig`](src/main/kotlin/ro/warren/analysis/DriftConfig.kt). `analyze(history, now)` face totul dintr-o apelare: construiește tiparul din primele zile și caută deriva în zilele de după.

Testează: `./gradlew :feature:analysis:test`
