# feature:child: aplicația copilului

- `ChildHomeScreen` arată că Warren rulează și pornește serviciul de accesibilitate. **Funcțional.** În build-ul de debug are și butoanele „Demo: adaugă 14 zile de istoric” (istoric simulat cu derivă, trimis prin releu), „Demo: șterge istoricul demo” (rămân doar datele reale) și „Demo: simulează un semnal grav”. „Trimite raportul acum” trimite raportul criptat spre părinte.
- `CrisisScreen` e ecranul de criză. **Funcțional.** Apare la semnale grave, indiferent de setări, și conține:
  - un mesaj care nu acuză și nu spune că a fost urmărit;
  - un cerc de respirație (`BreathingCircle`, 4 secunde inspiră, 4 secunde expiră);
  - butoanele pentru Telefonul Copilului (116 111) și 112. Deschid aplicația de telefon cu numărul completat, fără să sune singure și fără permisiuni;
  - „Sunt bine, închide”, care îl întoarce pe copil unde era.
- `ChildStatsCard` e raportul propriu al copilului, după `ChildVisibility`. **Funcțional.** FULL arată platformele și categoriile cu procente din ultimele 7 zile, PARTIAL doar sugestia, MINIMAL nimic. Fără alerte și fără comparație cu „normalul”. Etichetele, pe limba copilului, sunt în `ChildLabels`.
- Sugestia (`suggestion` din `TodayCards.kt`) **nu laudă și nu încurajează derularea**. În ordine: atenționează la ore târzii, la mult timp (peste 120 de postări pe zi), la o categorie de risc prea prezentă sau la un feed îngust; altfel spune „Nimic de semnalat azi.” Testele din `SuggestionTest` interzic formulări ca „continuă” sau „ține-o”.
- `CollectorOffCard` apare sus, cu roșu, când serviciul de accesibilitate nu rulează: explică drumul din setări și are buton spre ele. Apare și în setările părintelui, ca să nu pară că setările au efect.
- În build-ul de debug, `RecentPostsCard` arată ultimele 5 postări citite și cum au fost clasificate, pentru demo.
- `AiSettingCard` e comutatorul pentru analiza AI, în setările părintelui: descărcarea modelului (doar pe Wi-Fi), progresul și erorile. Când analiza e pornită, ecranul copilului spune asta.
- Setările blocate cu PIN-ul părintelui (`ParentSettingsScreen`): se deschid doar după PIN și permit alegerea vizibilității și resetarea. Vârsta e încă de făcut.

## Cum ajunge un semnal grav la ecranul de criză

`ContentPipeline` (clasificare `SEVERE`) → `SevereSignalHandler` din `app` → `CrisisActivity`, care afișează `CrisisScreen` peste TikTok. Serviciul de accesibilitate activ îi permite aplicației să deschidă ecranul din fundal. Ca să nu-l bombardeze pe copil, ecranul apare cel mult o dată la 10 minute.
