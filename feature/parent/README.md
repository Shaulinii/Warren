# feature:parent: aplicația părintelui

Interfața părintelui cu 3 ecrane, navigată din `ParentHomeScreen`:
1. **Acasă** (`ParentChildrenScreen`): lista copiilor conectați (plus un profil exemplu pentru demo), cu orele petrecute și mini-grafic săptămânal.
2. **Raportul copilului** (`ChildReportScreen`): timpul estimat pe telefon și pe aplicații, alerta de derivă, graficul de derivă, obiceiurile, subiectele și dovada criptării (`ServerViewCard`).
3. **Sfaturi** (`ParentAdviceScreen`): pagină dedicată pentru ghidul de conversație pe categorii de risc, pașii de resetare a algoritmului și resursele de sprijin.

**Kit**, iepurașul din `core:ui`, apare pe cardul de alertă (îngrijorat), pe „nimic neobișnuit” (calm) și pe copilul care n-a trimis încă date, în listă și în raport (curios). Se uită după degetul părintelui pe toate taburile.

## Ce primește

`ParentHomeScreen(children: List<ParentChildProfile>, loading, onLoadDemo, onClearDemo)`. Fiecare `ParentReport` conține doar ce primește părintele prin `ParentMessage`: rezumatele zilnice, tiparul de referință și alertele. Fără textul postărilor.

`app` construiește raportul real (`ParentInbox`) și rapoartele demo (`DemoReport.kt`). Modulul ăsta doar le calculează și afișează.

## Fișierele

| Fișier | Ce face |
|---|---|
| `ParentHomeScreen.kt` | navigația părintelui între `Acasă`, `Raportul copilului` și `Sfaturi` |
| `ParentChildrenScreen.kt` | pagina Acasă cu cardurile copiilor, timpul estimat și mini-graficele săptămânale |
| `ChildReportScreen.kt` | raportul personal al copilului selectat: timp pe telefon, aplicații și analiza feed-ului |
| `ParentAdviceScreen.kt` | pagina separată de sfaturi, filtrabilă pe categorii de risc |
| `WeeklyTimeChart.kt` | graficul cu bare pe ultimele 7 zile |
| `ScreenTime.kt` | calculul estimat al timpului pe zi, săptămână și aplicație (Kotlin pur, testat în `ScreenTimeTest`) |
| `ParentReport.kt` | datele ecranului (`ParentReport`, `ServerView`, `ParentChildProfile`) |
| `ParentCards.kt` | cardul de alertă (cu buton spre pagina de Sfaturi), „nimic neobișnuit”, subiectele urmărite |
| `DriftChart.kt` | graficul de derivă: procentul zilnic, linia punctată a tiparului, zona roșie a derivei |
| `HabitsCard.kt` | obiceiurile din ultimele 3 zile față de primele zile: ore târzii, varietatea feed-ului |
| `ViewingHabits.kt` | calculul pentru `HabitsCard`, cu pragurile de atenționare (testat) |
| `ConversationGuide.kt` | pașii pentru discuție, separați pe deschidere, categorie și resetarea algoritmului |
| `Labels.kt` | numele categoriilor de risc în română, procente (subiectele și platformele sunt în `core:ui`) |
| `ServerViewCard.kt` | dovada criptării: octeții văzuți de server |
| `SevereSignalCard.kt` | alertă imediată la semnale grave |

## De făcut

- Setarea de vizibilitate pentru copil (minim, parțial, complet) direct din telefonul părintelui.
- Multi-pairing real pe mai multe dispozitive fizice și timp real din `UsageStatsManager`.

## Mai mulți copii, notificări și profil

- `ParentTopBar`: sus apare copilul curent. Apeși pe el și alegi alt copil, „Toți copiii” sau „Adaugă un copil”. Tot acolo sunt clopoțelul cu notificările necitite și profilul părintelui.
- `ParentNotificationsScreen`: istoricul alertelor (derivă, semnale grave). Apeși pe o alertă și ajungi la raportul copilului.
- `ParentProfileScreen`: numele părintelui, copiii (editezi numele, scoți un copil, adaugi unul nou), notificările, schimbarea PIN-ului și resetarea.
- Cererile copilului (`ChildRequest`) apar ca notificare și ca `ChildRequestCard` sus în raportul lui. „Am nevoie de ajutor” e urgentă, cu roșu. Textele sunt în `ChildRequestTexts.kt`.
- Lângă numele copilului apare vârsta, aleasă când a fost adăugat.
- Tipurile `ParentNotification`, `ParentAccount` și `ParentAccountActions` sunt doar pentru interfață. Stocarea și QR-ul le leagă `app` (`ParentHome.kt`).
