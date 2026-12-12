# Warren: cine ce face 🐇

Prezentarea e **în seara asta (2026-12-12)**. Cu o oră înainte, **feature freeze**: după aceea doar reparăm, nu mai adăugăm nimic.

Fiecare listă e în ordine descrescătoare: **primul task e cel mai important**. Când îl termini, bifezi și treci la următorul.

- 🔴 = trebuie gata înainte de prezentare
- 🟡 = dacă rămâne timp până la freeze
- 🟢 = după hackathon, pentru o versiune adevărată

Regula de aur: orice task se judecă după întrebarea *„ajută demo-ul să meargă sigur?”*. Dacă nu, așteaptă. Fluxul de lucru e în [CLAUDE.md](CLAUDE.md): analizăm, verificăm, implementăm, testăm, arătăm pe telefon, apoi commit.

---

## Oti404: integrare, demo și pitch

Tu ții firul: ce intră în `main`, cum curge demo-ul, cine vorbește când.

- [x] 🔴 **Merge PR #14 în `main`.** Aduce datele reale, trimiterea la 5 postări și statisticile copilului. `main` trebuie să fie mereu bun de prezentat.
- [ ] 🔴 **Hotărăște cum ajung telefoanele la releu pe scenă.**
  - Varianta 1, cablu USB + `adb reverse`: merge acum, dar telefoanele stau legate de laptop.
  - Varianta 2, releul pe IP-ul laptopului în Wi-Fi: telefoanele sunt libere, dar depinde de rețeaua sălii. Trebuie testată acolo.
- [ ] 🔴 **Verifică PIN-ul părintelui.** După un force-stop, S23 părea să deschidă panoul fără PIN. Dacă se confirmă, se repară (`MainActivity`, `parentUnlocked`).
- [ ] 🔴 **Două repetiții complete pe build-ul din `main`**, cronometrate. Ordinea e cea din CLAUDE.md:
  1. rolul, PIN-ul și QR-ul;
  2. scroll pe TikTok;
  3. demo-ul de 14 zile și alerta;
  4. semnalul grav și ecranul de criză;
  5. „Ce a văzut serverul”.
- [ ] 🔴 **Planul B.** Ai un APK de rezervă și o înregistrare video a demo-ului, ca să o pui pe ecran dacă ceva cade live.
- [ ] 🟡 **Butonul „Demo: adaugă doar istoric normal”.** Pune 13 zile liniștite, iar un scroll live pe reels de diete declanșează alerta reală, pe scenă. E cel mai puternic moment posibil al demo-ului (~20 min).
- [ ] 🟡 **Scriptul de pitch**, 3 minute:
  - problema: feed-ul derivă fără ca nimeni să observe;
  - de ce nu e spionaj: textul rămâne pe telefon și totul e criptat;
  - demo;
  - ce urmează.
- [ ] 🟢 **Releul găzduit pe un server real**, cu HTTPS, în loc de laptop.

---

## Gabone: colectoarele și clasificatorul

Tu faci ca Warren să „vadă” corect. Dacă parserul ratează, tot restul arată gol.

- [ ] 🔴 **Verifică parserul TikTok pe versiunea de pe POCO**, chiar înainte de prezentare. TikTok își schimbă des id-urile. Verifici în `adb logcat -s WarrenCollector` că apar autorul, descrierea și hashtag-urile.
- [ ] 🔴 **Hashtag-urile lipite trebuie să se potrivească.**
  - Etichete ca `#whatieatinaday`, `#wieiad`, `#caloriedeficit` și `#skinnytok` ar trebui să intre la `BODY_IMAGE`.
  - Acum unele trec ca „Altele”: la test, 80% din feed a ieșit „Altele”.
  - Faci câteva teste unitare cu descrieri reale.
  - *Parțial (PR #16):* `#whatieatinaday` și `#skinnytok` intră deja la `BODY_IMAGE`; `#wieiad` și `#caloriedeficit` încă nu.
- [ ] 🟡 **Mai puțin „Altele”.**
  - Cuvinte-cheie pentru temele care apar des: mâncare, gătit, mașini, bricolaj, animale.
  - Un feed cu 80% „Altele” arată prost în grafic.
- [x] 🟡 **Instagram Reels și YouTube Shorts.** Măcar un test real pe telefon pentru fiecare, ca să putem spune „merge pe 3 platforme” fără să mințim. *Verificate pe Pixel 7 Pro (PR #10).*
- [ ] 🟢 **Clasificator mai deștept**: scoruri în loc de potrivire exactă, sinonime în română și engleză, slang („unalive”, „ana”, „mia”).
  - *Parțial (PR #16):* slang-ul, sinonimele RO/EN, codurile emoji și categoria `EXTREMISM` sunt gata. Scorurile nu.

---

## Jiglau: frontend, ecranele părintelui ✨

Părintele trebuie să înțeleagă în 3 secunde dacă e ceva de făcut. Calm, cald, fără panică.

- [ ] 🔴 **Un singur „card-erou” sus, cu starea feed-ului.**
  - Verde pal + „Totul arată ca de obicei” 🌿 sau chihlimbar + „Ceva s-a schimbat în ultimele zile” 🍂.
  - Folosește culorile din `core/ui/Theme.kt` (`Green`, `GreenPale`, `AlertPale`), nu roșu de alarmă.
- [ ] 🔴 **Graficul de derivă, mai citibil.**
  - Zona de peste „normal” colorată discret, cu etichetă pe ultima zi („30% azi”).
  - O mică animație la intrare, cu linia care se desenează.
- [ ] 🟡 **Ghidul de conversație ca 3 carduri pe care le dai cu degetul**: „Cum deschizi subiectul”, „Ce să nu spui”, „Unde ceri ajutor”. E feature-ul care ne diferențiază: nu doar alertăm, ci ajutăm.
- [ ] 🟡 **„Ce a văzut serverul”, mai spectaculos.** Pui unul lângă altul ce știe părintele (categorii și procente) și ce vede serverul (hex criptat). Juriul înțelege confidențialitatea dintr-o privire.
- [ ] 🟡 **Notificare pe telefonul părintelui** când vine o alertă prin releu. O notificare Android adevărată pe S23, în timpul demo-ului, impresionează mult.
- [ ] 🟢 **Rezumatul săptămânal**, duminică seara: „Săptămâna asta: mai mult sport, mai puțin gaming”, cu o sugestie de activitate împreună.

---

## Dodu: frontend, copilul, asocierea și identitatea vizuală 🎨

Copilul trebuie să simtă că Warren e de partea lui, nu un paznic.

- [ ] 🔴 **Iconița aplicației și ecranul de pornire.** Un iepuraș (warren = vizuină de iepuri) 🐇 în verdele nostru. Acum avem iconița implicită, și se vede pe scenă.
- [ ] 🔴 **Ecranul de alegere a rolului și asocierea.**
  - O ilustrație sau un emoji mare pentru „Părinte” și „Copil”.
  - După scanarea QR, o animație scurtă de succes ✅ „V-ați conectat!”. E primul lucru pe care îl vede juriul.
- [ ] 🟡 **Ecranul copilului, mai prietenos.**
  - Textul de confidențialitate devine 3 iconițe cu câte o frază: 🔒 „Nu facem capturi”, 📱 „Postările rămân la tine”, 👀 „Vezi și tu ce vede părintele”.
  - Butoanele de demo pleacă jos, sub un separator discret.
- [ ] 🟡 **Cardul „Feed-ul tău”** (`ChildStatsCard`):
  - câte un emoji pe categorie (🍔 Mâncare, 🎵 Muzică, 💪 Fitness);
  - sugestia ca un balon de chat;
  - când feed-ul e echilibrat, un mic „Bravo!” 🎉.
- [ ] 🟡 **Ecranul de criză.** Cercul de respirație, cu un gradient lent și un text care alternează „Inspiră… / Expiră…”. Trebuie să fie cel mai liniștitor ecran din aplicație.
- [ ] 🟢 **„Explorează altceva” pentru copil**: când feed-ul derivă, îi propune 3 teme noi (un sport, un hobby, un creator pozitiv), cu link direct în TikTok sau YouTube.
- [ ] 🟢 **Temă luminoasă și întunecată, consecventă.** Acum telefoanele arată tema întunecată a sistemului, iar `Theme.kt` are paleta „Sand” luminoasă. Alegem una pentru demo.

---

## Idei de feature-uri faine, pentru după hackathon 💡

- **Timpul petrecut pe aplicații** (`UsageStatsManager`): la asociere, părintele vede imediat câte ore pe zi petrece copilul pe TikTok și Instagram, din istoricul Android.
- **Import din „Descarcă datele tale”** (TikTok și Instagram), ca analiza să înceapă cu istoric, nu de la zero.
- **Modul „împreună”**: părintele și copilul văd același rezumat și pot lăsa câte o reacție, fără mesaje.
- **Extensia de browser**, pentru TikTok și YouTube pe laptop.
- **Mai mulți copii pe același părinte**, fiecare cu cardul lui.
