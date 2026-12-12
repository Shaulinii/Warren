# feature:child: aplicația copilului

## Două designuri, după vârstă

Vârsta vine din codul QR, aleasă de părinte când adaugă copilul. `AgeTier.fromAge` decide: sub 11 ani `YOUNG`, altfel `TEEN` (și când vârsta lipsește).

- **Sub 11 ani: „Lumea lui Kit”** (`YoungHomeScreen`, în `KidTheme` din core:ui). Kit vorbește la persoana I dintr-un balon (`SpeechBubble`). Are trei butoane mari: „Am nevoie de ajutor”, „Vreau să vorbim” și „Cum mă simt azi?”. Pastila „Ce fac eu pe telefonul tău?” deschide `KitStoryScreen`, confidențialitatea explicată în 3 cartonașe. „Am nevoie de ajutor” și semnalele grave deschid `KitCalmScreen`: Kit calm, respirație și un singur buton mare, „Sună un adult” (116 111), plus 112 mai mic.
- **De la 11 ani: designul calm** (`ChildHomeScreen`), descris mai jos.

## Ce are copilul, în ambele variante

- `SupportCard`: „Am nevoie de ajutor” și „Vreau să vorbim” trimit părintelui un `ParentMessage.ChildRequest`, criptat, prin releu. Starea trimiterii e în `ChildRequestState`. Sub ele sunt 116 111 și 112.
- `MoodCheckIn`: cinci emoji. Starea rămâne pe telefon; pleacă la părinte doar dacă copilul apasă „Spune-i părintelui”.
- `ProtectionStatusCard`: asociat, ce citește acum, când a plecat ultimul raport criptat. Duce la `ParentViewScreen`, „Ce vede părintele meu”: ce vede și ce nu vede niciodată.
- `ChildStatsCard`, sub titlul „Săptămâna ta”, doar la 11+.
- Fără limite de timp și fără blocarea aplicațiilor.

## Ecranele

- `ChildHomeScreen` arată că Warren rulează și pornește serviciul de accesibilitate. **Funcțional.** În build-ul de debug (`ChildDemoActions`, `DemoButtons`) are și butoanele „Demo: adaugă 14 zile de istoric” (istoric simulat cu derivă, trimis prin releu), „Demo: șterge istoricul demo” (rămân doar datele reale) și „Demo: simulează un semnal grav”. „Trimite raportul acum” trimite raportul criptat spre părinte.
- `CrisisScreen` e ecranul de criză. **Funcțional.** Apare la semnale grave, indiferent de setări, și conține:
  - un mesaj care nu acuză și nu spune că a fost urmărit;
  - un cerc de respirație (`BreathingCircle`, 4 secunde inspiră, 4 secunde expiră);
  - butoanele pentru Telefonul Copilului (116 111) și 112. Deschid aplicația de telefon cu numărul completat, fără să sune singure și fără permisiuni;
  - „Sunt bine, închide”, care îl întoarce pe copil unde era.
- `ChildStatsCard` e raportul propriu al copilului, după `ChildVisibility`. **Funcțional.** FULL arată platformele și categoriile cu procente din ultimele 7 zile, PARTIAL doar sugestia, MINIMAL nimic. Fără alerte și fără comparație cu „normalul”. Etichetele, pe limba copilului, sunt în `ChildLabels`.
- Sugestia (`suggestion` din `TodayCards.kt`) **nu laudă și nu încurajează derularea**. În ordine: atenționează la ore târzii, la mult timp (peste 120 de postări pe zi), la o categorie de risc prea prezentă sau la un feed îngust; altfel spune „Nimic de semnalat azi.” Testele din `SuggestionTest` interzic formulări ca „continuă” sau „ține-o”.
- `CollectorOffCard` apare sus, cu roșu, când serviciul de accesibilitate nu rulează: explică drumul din setări și are buton spre ele. Apare și în setările părintelui, ca să nu pară că setările au efect.
- `AiSettingCard` e comutatorul pentru analiza AI, în setările părintelui: descărcarea modelului (doar pe Wi-Fi), progresul și erorile. Când analiza e pornită, ecranul copilului spune asta.
- Setările blocate cu PIN-ul părintelui (`ParentSettingsScreen`): se deschid doar după PIN și permit alegerea vizibilității și resetarea. Vârsta se alege la asociere, pe telefonul părintelui.

## Cum ajunge un semnal grav la ecranul de criză

`ContentPipeline` (clasificare `SEVERE`) → `SevereSignalHandler` din `app` → `CrisisActivity`, care afișează `CrisisScreen` peste TikTok. Serviciul de accesibilitate activ îi permite aplicației să deschidă ecranul din fundal. Ca să nu-l bombardeze pe copil, ecranul apare cel mult o dată la 10 minute.
