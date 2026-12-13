# feature:parent: aplicația părintelui

Interfața părintelui cu 3 ecrane, navigată din `ParentHomeScreen`:
1. **Acasă** (`ParentChildrenScreen`): lista copiilor conectați (plus un profil exemplu pentru demo), cu orele petrecute și mini-grafic săptămânal. Copiii sunt sortați după cel mai urgent lucru (ajutor, semnal grav, „vreau să vorbim”, derivă, zi grea), iar lângă nume apare ce a cerut copilul el însuși, ca părintele să vadă fără să deschidă notificările (`ChildCardHeader`).
2. **Raportul copilului** (`ChildReportScreen`): sus, un singur card cu tot ce cere atenția (`AttentionCard`): rânduri la fel, cel mai urgent primul, și un singur buton spre sfaturi. Cererile și semnalele au pe rând „Am rezolvat” sau „Am vorbit”: rândul dispare din card și insigna din listă, până vine o cerere nouă. Ce a rezolvat părintele se ține minte pe telefonul lui (`ParentProfileStore.markHandled`). Deriva nu se închide de mână: trece singură când feed-ul revine. Dacă nu e nimic, cardul „Nimic neobișnuit”. Apoi timpul estimat, graficul de derivă, obiceiurile și subiectele.
3. **Sfaturi** (`ParentAdviceScreen`): pagină dedicată pentru ghidul de conversație pe categorii de risc, pașii de resetare a algoritmului și resursele de sprijin.

**Kit**, iepurașul din `core:ui`, apare o singură dată în lista copiilor, în antet lângă „Copiii tăi”, ca toate cardurile copiilor să arate la fel. În raport apare pe cardul de atenție (îngrijorat), pe „nimic neobișnuit” (calm) și când copilul n-a trimis încă date (curios). Se uită după degetul părintelui pe toate taburile.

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
| `ParentReport.kt` | datele ecranului (`ParentReport`, `ParentChildProfile`) |
| `ParentCards.kt` | cardul de alertă (cu buton spre pagina de Sfaturi), „nimic neobișnuit”, subiectele urmărite |
| `DriftChart.kt` | graficul de derivă: procentul zilnic, linia punctată a tiparului, zona colorată a derivei, bine vizibilă |
| `NotificationGroups.kt` | `forDisplay()`: apăsările repetate de același fel, la același copil și în aceeași zi, devin o notificare („de 3 ori”); ce a rezolvat părintele e marcat |
| `NameField.kt` | câmpul de nume cu „Salvează” din profilul părintelui |
| `HabitsCard.kt` | obiceiurile din ultimele 3 zile față de primele zile: ore târzii, varietatea feed-ului. „Schimbă ora” deschide `LateNightDialog`: părintele alege pentru fiecare copil orice oră sau oprește comutatorul „Limită de oră”; implicit e recomandarea pentru vârstă. Alegerea se salvează pe telefonul părintelui (`ParentProfileStore`) |
| `ViewingHabits.kt` | calculul pentru `HabitsCard`, cu pragurile de atenționare (testat) |
| `ConversationGuide.kt` | pașii pentru discuție, separați pe deschidere, categorie și resetarea algoritmului |
| `Labels.kt` | numele categoriilor de risc în română, procente (subiectele și platformele sunt în `core:ui`) |
| `Attention.kt` | ce cere atenția părintelui, adunat și ordonat: cereri, semnale grave, derivă (Kotlin pur, testat) |
| `AttentionCard.kt` | cardul unic de atenție din raport |
| `ChildCardHeader.kt` | antetul cardului unui copil, cu insigna cererii lângă nume |

## De făcut

- Setarea de vizibilitate pentru copil (minim, parțial, complet) direct din telefonul părintelui.
- Multi-pairing real pe mai multe dispozitive fizice și timp real din `UsageStatsManager`.

## Mai mulți copii, notificări și profil

- `ParentTopBar`: sus apare copilul curent. Apeși pe el și alegi alt copil, „Toți copiii” sau „Adaugă un copil”. Tot acolo sunt clopoțelul cu notificările necitite și profilul părintelui.
- `ParentNotificationsScreen`: istoricul alertelor și al cererilor copilului. Cererile repetate în aceeași zi apar o singură dată, cu „de N ori”. Ce a rezolvat părintele apare gri, cu „Rezolvat” lângă oră, și nu mai intră în numărul de necitite. Apeși pe o alertă și ajungi la raportul copilului.
- „Editează profilul” (din profilul părintelui) schimbă numele și vârsta copilului. Vârsta schimbă recomandările de pe telefonul părintelui, de exemplu ora târzie; aspectul de pe telefonul copilului rămâne cel ales la asociere.
- Pe cardul fiecărui copil din listă, „Timp estimat în feed” stă sub grafic, pe un rând, lângă „Vezi raportul complet →”.
- `ParentProfileScreen`: numele părintelui, copiii (editezi numele, scoți un copil, adaugi unul nou), notificările, schimbarea PIN-ului și resetarea.
- Cererile copilului (`ChildRequest`) apar ca notificare, ca insignă lângă nume în lista copiilor și ca rând în cardul de atenție din raport. „Am nevoie de ajutor” e urgentă, cu roșu. Textele sunt în `ChildRequestTexts.kt`.
- Lângă numele copilului apare vârsta, aleasă când a fost adăugat.
- Tipurile `ParentNotification`, `ParentAccount` și `ParentAccountActions` sunt doar pentru interfață. Stocarea și QR-ul le leagă `app` (`ParentHome.kt`).
