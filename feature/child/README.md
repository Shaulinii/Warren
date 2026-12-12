# feature:child: aplicația copilului

- `ChildHomeScreen` arată că Warren rulează și pornește serviciul de accesibilitate. **Funcțional.** În build-ul de debug are și butoanele „Demo: adaugă 14 zile de istoric” (istoric simulat cu derivă, trimis prin releu), „Demo: șterge istoricul demo” (rămân doar datele reale) și „Demo: simulează un semnal grav”. „Trimite raportul acum” trimite raportul criptat spre părinte.
- `CrisisScreen` e ecranul de criză. **Funcțional.** Apare la semnale grave, indiferent de setări, și conține:
  - un mesaj care nu acuză și nu spune că a fost urmărit;
  - un cerc de respirație (`BreathingCircle`, 4 secunde inspiră, 4 secunde expiră);
  - butoanele pentru Telefonul Copilului (116 111) și 112. Deschid aplicația de telefon cu numărul completat, fără să sune singure și fără permisiuni;
  - „Sunt bine, închide”, care îl întoarce pe copil unde era.
- `ChildStatsCard` e raportul propriu al copilului, după `ChildVisibility`. **Funcțional.** FULL arată categoriile cu procente din ultimele 7 zile, PARTIAL doar sugestia de reechilibrare, MINIMAL nimic. Fără alerte și fără comparație cu „normalul”. Etichetele, pe limba copilului, sunt în `ChildLabels`.
- Setările blocate cu PIN-ul părintelui (`ParentSettingsScreen`): se deschid doar după PIN și permit alegerea vizibilității și resetarea. Vârsta e încă de făcut.

## Cum ajunge un semnal grav la ecranul de criză

`ContentPipeline` (clasificare `SEVERE`) → `SevereSignalHandler` din `app` → `CrisisActivity`, care afișează `CrisisScreen` peste TikTok. Serviciul de accesibilitate activ îi permite aplicației să deschidă ecranul din fundal. Ca să nu-l bombardeze pe copil, ecranul apare cel mult o dată la 10 minute.
