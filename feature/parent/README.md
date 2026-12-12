# feature:parent: aplicația părintelui

Ecranul principal al părintelui. Stare: **funcțional pe date demo**. Pe drumul real, datele vor veni de la telefonul copilului, prin transport.

## Ce primește

`ParentHomeScreen(report: ParentReport?, loading, onLoadDemo, onClear)`. `ParentReport` conține doar ce primește părintele prin `ParentMessage`: rezumatele zilnice, tiparul de referință și alertele. Fără textul postărilor.

`app` construiește raportul (`app/.../DemoReport.kt`). Modulul ăsta doar îl afișează.

## Fișierele

| Fișier | Ce face |
|---|---|
| `ParentHomeScreen.kt` | ecranul: starea goală cu butonul de demo, sau raportul |
| `ParentReport.kt` | datele ecranului și ce categorie arată graficul |
| `ParentCards.kt` | cardul de alertă (cu ghidul care se deschide), „nimic neobișnuit”, subiectele urmărite |
| `DriftChart.kt` | graficul: procentul zilnic, linia punctată a tiparului, zona roșie a derivei |
| `HabitsCard.kt` | obiceiurile din ultimele 3 zile față de primele zile: platforme, ore târzii, varietatea feed-ului |
| `ViewingHabits.kt` | calculul pentru `HabitsCard`, cu pragurile de atenționare (testat) |
| `ConversationGuide.kt` | pașii pentru discuție, comuni plus specifici fiecărei categorii |
| `Labels.kt` | numele categoriilor de risc în română, procente (subiectele și platformele sunt în `core:ui`) |

## De făcut

- Setarea de vizibilitate pentru copil (minim, parțial, complet).
- Primirea raportului real prin `AlertTransport`, în locul butonului de demo.
