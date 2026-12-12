# feature:parent: aplicația părintelui

Ecranul principal al părintelui. Stare: **funcțional** (atât pe date demo, cât și pe rapoarte reale venite prin releu).

## Ce primește

`ParentHomeScreen(report: ParentReport?, loading, onLoadDemo, onClear)`. `ParentReport` conține doar ce primește părintele prin `ParentMessage`: rezumatele zilnice, tiparul de referință, alertele și rezumatul criptat văzut de server (`ServerView`). Fără textul postărilor.

`app` construiește raportul (`app/.../DemoReport.kt` pentru demo, `app/.../ParentInbox.kt` pentru releu). Modulul ăsta doar îl afișează.

## Fișierele

| Fișier | Ce face |
|---|---|
| [`ParentHomeScreen.kt`](src/main/kotlin/ro/warren/feature/parent/ParentHomeScreen.kt) | ecranul: selectorul de copii, starea goală cu butonul de demo sau raportul |
| [`ChildProfileUi.kt`](src/main/kotlin/ro/warren/feature/parent/ChildProfileUi.kt) | bara de comutare rapidă între profilurile copiilor |
| [`ManageChildrenSheet.kt`](src/main/kotlin/ro/warren/feature/parent/ManageChildrenSheet.kt) | foaia modală pentru administrarea profilurilor (avatar, redenumire, ștergere QR) |
| [`FeedStatusHeroCard.kt`](src/main/kotlin/ro/warren/feature/parent/FeedStatusHeroCard.kt) | cardul-erou de sus: verde pal („Totul arată ca de obicei” 🌿) sau chihlimbar („Ceva s-a schimbat în ultimele zile” 🍂) |
| [`DriftChart.kt`](src/main/kotlin/ro/warren/feature/parent/DriftChart.kt) | graficul animat: linia punctată a tiparului, zona chihlimbar peste normal și eticheta „X% azi” pe ultima zi |
| [`HabitsCard.kt`](src/main/kotlin/ro/warren/feature/parent/HabitsCard.kt) | obiceiurile din ultimele 3 zile față de primele zile: platforme, ore târzii, varietatea feed-ului |
| [`ViewingHabits.kt`](src/main/kotlin/ro/warren/feature/parent/ViewingHabits.kt) | calculul pentru `HabitsCard`, cu pragurile de atenționare (testat) |
| [`ConversationGuide.kt`](src/main/kotlin/ro/warren/feature/parent/ConversationGuide.kt) | datele ghidului structurate în 3 carduri pe categorie de risc |
| [`ConversationGuideCards.kt`](src/main/kotlin/ro/warren/feature/parent/ConversationGuideCards.kt) | cele 3 carduri glisabile („Cum deschizi subiectul”, „Ce să nu spui”, „Unde ceri ajutor”) |
| [`ServerViewCard.kt`](src/main/kotlin/ro/warren/feature/parent/ServerViewCard.kt) | comparația unul lângă altul: „Ce știi tu” (categorii și procente) vs „Ce vede serverul” (hex criptat) |
| [`ParentCards.kt`](src/main/kotlin/ro/warren/feature/parent/ParentCards.kt) | `SectionCard` și `TopicsCard` (subiectele urmărite) |
| [`WeeklySummary.kt`](src/main/kotlin/ro/warren/feature/parent/WeeklySummary.kt) | logica rezumatului săptămânal (compară ultimele 7 zile cu săptămâna anterioară + sugestie) |
| [`WeeklySummaryCard.kt`](src/main/kotlin/ro/warren/feature/parent/WeeklySummaryCard.kt) | cardul „Rezumatul săptămânal” de duminică seara |
| [`SevereSignalCard.kt`](src/main/kotlin/ro/warren/feature/parent/SevereSignalCard.kt) | cardul pentru semnal grav, cu opțiune de închidere |
| [`ParentReport.kt`](src/main/kotlin/ro/warren/feature/parent/ParentReport.kt) | datele ecranului și ce categorie arată graficul |
| [`Labels.kt`](src/main/kotlin/ro/warren/feature/parent/Labels.kt) | numele categoriilor de risc în română, procente (subiectele și platformele sunt în `core:ui`) |
| [`ConversationGuideTest.kt`](src/test/kotlin/ro/warren/feature/parent/ConversationGuideTest.kt) | teste unitare pentru cele 3 carduri ale ghidului |
| [`WeeklySummaryTest.kt`](src/test/kotlin/ro/warren/feature/parent/WeeklySummaryTest.kt) | teste unitare pentru rezumatul săptămânal |
| [`ViewingHabitsTest.kt`](src/test/kotlin/ro/warren/feature/parent/ViewingHabitsTest.kt) | teste unitare pentru calculul obiceiurilor de vizionare |
