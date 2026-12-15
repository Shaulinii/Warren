# Warren

**Îi arătăm părintelui când feed-ul copilului alunecă, fără să-i citim telefonul.**

Aplicație Android construită în echipă, la Hermes Hackathon 2026. Warren observă cum se schimbă în timp feed-ul unui copil pe TikTok, YouTube Shorts și Instagram Reels și îl anunță pe părinte doar când apare o derivă susținută spre conținut îngrijorător. Datele brute nu pleacă niciodată de pe telefonul copilului.

[![Video de prezentare Warren (25 s)](media/warren-demo-poster.jpg)](media/warren-demo.mp4)

*Video de prezentare, 25 de secunde.*

## Problema

E 11 seara. Ușa camerei e închisă. Feed-ul unui adolescent se poate schimba complet în câteva săptămâni, de exemplu spre diete extreme și imaginea corpului, iar părintele află ultimul. Aplicațiile de control parental existente aleg de obicei între două extreme: fie citesc tot (mesaje, capturi de ecran), fie nu văd nimic util.

## Soluția

Warren alege o cale de mijloc: **părintele vede tendința, nu postările.**

1. Pe telefonul copilului, aplicația citește doar textul postărilor (creator, descriere, hashtag-uri) și le clasifică local, pe subiecte și categorii de risc.
2. Din primele zile se construiește un tipar de referință. Alerta apare doar când feed-ul iese din tipar câteva zile la rând, nu pentru un video izolat.
3. Părintele primește alerta, un grafic al evoluției și un ghid de conversație: cum deschide subiectul fără reproșuri.
4. La semnale grave, cum ar fi autovătămarea, copilul vede imediat un ecran de sprijin cu numere de ajutor.

| Alerta de derivă | Graficul | Ghidul de conversație | Telefonul copilului |
|---|---|---|---|
| ![Alerta de derivă pe telefonul părintelui](media/screenshots/parinte-alerta.png) | ![Graficul derivei](media/screenshots/parinte-grafic.png) | ![Ghidul de conversație](media/screenshots/parinte-ghid.png) | ![Ecranul principal al copilului](media/screenshots/copil-acasa.png) |

*Capturile folosesc profilul demo „Andrei”, 14 ani, cu 14 zile de istoric generat.*

## Arhitectura

```
Telefonul copilului                            Server              Telefonul părintelui
┌───────────────────────────────┐                                  ┌────────────────────┐
│ AccessibilityService          │                                  │                    │
│   → parser per platformă      │                                  │ Alerta de derivă   │
│ Clasificare locală            │  ── plic criptat E2E ──►  releu ──► Graficul           │
│ Tipar de referință            │     (serverul nu-l poate citi)   │ Ghid de conversație│
│ Detectarea derivei            │                                  │                    │
└───────────────────────────────┘                                  └────────────────────┘
   Postările rămân aici. Pleacă doar categorii și cifre.
```

Proiectul are 19 module Gradle, legate manual, fără framework de injecție:

- **`core:model`**: contractul. Doar tipuri de date și interfețe, Kotlin pur. Toate modulele comunică prin el.
- **`collector:*`**: serviciul de accesibilitate și câte un parser pentru TikTok, YouTube Shorts și Instagram Reels.
- **`feature:*`**: clasificare, analiză, transport, asociere prin QR, ecranele părintelui și ale copilului, generatorul de date demo.
- **`server:relay`**: releul HTTP, care mută doar plicuri criptate.

## Highlights tehnice

- **Confidențialitate prin design.** Fără capturi de ecran, fără procesare de imagine, fără citirea mesajelor. Postările nu părăsesc telefonul copilului; spre părinte pleacă doar un rezumat cu categorii și procente.
- **Criptare end-to-end.** Cheile se schimbă la asocierea prin QR. Mesajele sunt criptate cu ECDH P-256, HKDF și AES-256-GCM, iar serverul vede doar plicuri opace.
- **Detectarea derivei susținute.** Referința e media primelor 5 zile. O zi e „peste tipar” dacă o categorie de risc crește cu cel puțin 10 puncte procentuale și cel puțin se dublează. Alerta apare după 3 zile consecutive, iar zilele cu prea puține postări sunt ignorate.
- **Logica în Kotlin pur.** Parserele, clasificatorul, analiza, criptarea și transportul rulează și se testează pe calculator, fără telefon.
- **Două designuri, după vârstă.** Copiii mici primesc un univers prietenos, cu personajul Kit. Adolescenții primesc o interfață sobră și transparentă despre ce face aplicația.
- **Vizibilă pe telefonul copilului.** Aplicația nu se ascunde: copilul vede oricând ce colectează Warren.

## Echipa

| | Rol | |
|---|---|---|
| Otniel Iacob | Project manager | [LinkedIn](https://www.linkedin.com/in/otniel-iacob/) |
| Gabriel Feraru | Creative director | [LinkedIn](https://www.linkedin.com/in/gabriel-feraru/) |
| George Dumiter | Backend developer · Business | [LinkedIn](https://www.linkedin.com/in/george-dumiter-647a9a3b5/) |
| Sebastian Jiglău | Backend developer · Comunicare | [LinkedIn](https://www.linkedin.com/in/sebastian-jiglau-24bb09392/) |
| Dodu Daniel | Frontend developer | [LinkedIn](https://www.linkedin.com/in/dodu-daniel-658214392/) |

## Stack

Kotlin · Jetpack Compose · Room · AccessibilityService · Java Cryptography (ECDH, AES-GCM) · releu HTTP pe JDK, fără dependențe · MediaPipe (opțional, AI pe telefon)

## Cod

Codul sursă complet e în branch-ul [`main`](https://github.com/Shaulinii/Warren/tree/main).
