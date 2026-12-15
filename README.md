# Warren

Warren îi ajută pe părinți să observe când feed-ul copilului lor pe TikTok, Instagram sau YouTube începe să alunece spre conținut îngrijorător. Nu citește mesaje, nu face capturi de ecran și nu trimite datele brute nicăieri: analiza se face pe telefonul copilului, iar părintele primește doar tendințe și alerte criptate.

## Cuprins

- [Demo](#demo)
- [Cum funcționează](#cum-funcționează)
- [Funcționalități](#funcționalități)
  - [Bază și configurare](#bază-și-configurare)
  - [Colectarea datelor](#colectarea-datelor-pe-telefonul-copilului)
  - [Analiză](#analiză)
  - [Pentru părinte](#pentru-părinte)
  - [Pentru copil](#pentru-copil)
  - [Confidențialitate](#confidențialitate)
- [Model de finanțare](#model-de-finanțare)

## Demo

[![Video de prezentare Warren (25 s)](media/warren-demo-poster.jpg)](media/warren-demo.mp4)

*Apasă pe imagine pentru video-ul de 25 de secunde.*

| Alerta de derivă | Graficul | Ghidul de conversație | Telefonul copilului |
|---|---|---|---|
| ![Alerta de derivă pe telefonul părintelui](media/screenshots/parinte-alerta.png) | ![Graficul derivei pe 14 zile](media/screenshots/parinte-grafic.png) | ![Ghidul de conversație pentru părinte](media/screenshots/parinte-ghid.png) | ![Ecranul principal al copilului](media/screenshots/copil-acasa.png) |

Capturile sunt făcute pe telefoane reale, cu profilul demo „Andrei”, 14 ani, care are 14 zile de istoric generat.

## Cum funcționează

```
Telefonul copilului                        Server                Telefonul părintelui
┌──────────────────────────┐                                     ┌─────────────────────┐
│ Accessibility Service    │                                     │                     │
│   → text din postări     │                                     │ Raport zilnic       │
│ Clasificare locală       │  ── alerte criptate E2E ──►  releu ──►  Alerte            │
│ Tipar de referință       │     (serverul nu le poate citi)     │ Ghid de conversație │
│ Detectarea derivei       │                                     │                     │
└──────────────────────────┘                                     └─────────────────────┘
   Datele brute rămân aici.
```

## Funcționalități

### Bază și configurare

- O singură aplicație cu două roluri, **părinte** sau **copil**, alese la configurare.
- Telefoanele se asociază prin **cod QR**, care face și schimbul de chei de criptare.
- Setările din modul copil sunt blocate cu un **PIN al părintelui**.

### Colectarea datelor, pe telefonul copilului

- **Accessibility Service** citește textul postărilor din TikTok, Instagram și YouTube: creator, descriere, hashtag-uri, sunet.
- Fără capturi de ecran și fără procesarea video-ului.
- Duplicatele sunt eliminate, iar datele sunt salvate local.
- Opțional: o **extensie de browser** pentru versiunile web ale platformelor.

### Analiză

- Conținutul este clasificat zilnic pe **subiecte** și **categorii de risc**.
- Din primele zile de utilizare se construiește un **tipar de referință**.
- **Detectarea derivei:** alerta apare doar la o schimbare susținută, nu pentru un video izolat.
- **Semnalele grave**, cum ar fi autovătămarea, sunt detectate imediat.

### Pentru părinte

- **Raport zilnic de derivă**, cu graficul evoluției feed-ului în timp.
- **Alerte criptate end-to-end.**
- **Ghid de conversație:** cum să deschidă subiectul fără să-l acuze pe copil.
- Părintele alege ce vede copilul: **minim**, **parțial** sau **complet**, cu valori implicite după vârstă.

### Pentru copil

- Aplicația e **mereu vizibilă** și nu poate fi ascunsă.
- Copilul își vede propriul raport, dacă părintele permite, cu sugestii de reechilibrare a feed-ului.
- La semnale grave apare **ecranul cu resurse de criză**, indiferent de setări.
- Alertele **nu îi sunt afișate niciodată** în timp real.

### Confidențialitate

- Datele brute **nu pleacă niciodată** de pe telefonul copilului.
- Serverul doar transmite mai departe date criptate, **fără să le poată citi**.

## Structura proiectului

Proiectul e împărțit în module mici, fiecare cu un singur rol și cu propriul README. Modulele comunică doar prin contractele din `core:model`, iar `app` le leagă între ele.

| Modul | Rol | Stare |
|---|---|---|
| [`app`](app/) | leagă modulele, navigația | schelet |
| [`core/model`](core/model/) | contractele: tipuri de date și interfețe | ✅ |
| [`core/data`](core/data/) | stocarea locală și setările | ✅ |
| [`core/crypto`](core/crypto/) | criptarea end-to-end | ✅ |
| [`core/ui`](core/ui/) | tema și componentele comune | ✅ |
| [`collector/service`](collector/) | serviciul de accesibilitate | ✅ |
| [`collector/common`](collector/common/) | unealta comună de extragere pentru parsere | ✅ |
| [`collector/tiktok`](collector/tiktok/) | parserul TikTok | ✅ |
| [`collector/youtube`](collector/youtube/) | parserul YouTube Shorts | ✅ |
| [`collector/instagram`](collector/instagram/) | parserul Instagram Reels | ✅ |
| [`feature/classifier`](feature/classifier/) | clasificarea pe subiecte și risc | ✅ |
| [`feature/ai`](feature/ai/) | a doua opinie cu un model AI de pe telefon, opțională | ✅ |
| [`feature/analysis`](feature/analysis/) | drumul postărilor, detectarea derivei | ✅ |
| [`feature/transport`](feature/transport/) | transportul alertelor criptate | parțial |
| [`feature/demo`](feature/demo/) | istoricul simulat pentru demo | ✅ |
| [`feature/pairing`](feature/pairing/) | asocierea prin QR | ✅ |
| [`feature/parent`](feature/parent/) | ecranele părintelui | ✅ pe date demo |
| [`feature/child`](feature/child/) | ecranele copilului, ecranul de criză | ✅ ecranul de criză |
| [`server/relay`](server/relay/) | serverul-releu | funcțional |
| [`browser-extension`](browser-extension/) | extensia de browser | planificat |

### Build

Ai nevoie de Android Studio sau de JDK 17+ și Android SDK 36.

```bash
./gradlew assembleDebug   # build
./gradlew test            # testele unitare
./gradlew installDebug    # instalare pe telefonul conectat
```

Cum lucrăm pe proiect: [CLAUDE.md](CLAUDE.md).

## Model de finanțare

Pe scurt: freemium pentru familii, cu școlile și operatorii de telefonie ca principale surse de venit, plus open-source și „sponsorizează o familie” pentru încredere și impact social. Sunt trei surse de venit diferite și niciuna nu se bazează pe vânzarea datelor sau pe frica părinților.

### 1. Freemium pentru familii

| Gratuit | Abonament de familie |
|---|---|
| Un copil | Mai mulți copii |
| TikTok | Toate platformele |
| Raport săptămânal | Raport zilnic |
| Canalul de criză | Ghid de conversație |

Siguranța de bază nu stă în spatele unei plăți.

### 2. Școli, prin rapoarte anonime pe clasă

Școala cumpără licențe pentru părinți. În schimb, consilierul școlar primește doar tendințe agregate și anonime, de exemplu: *„la clasa a VII-a, conținutul de tip X a crescut cu 20% luna asta”*.

- Consilierul nu primește nimic despre un elev anume.
- Datele apar doar peste un prag minim de elevi, ca nimeni să nu poată fi identificat.
- Consilierul poate planifica un atelier exact pe problema care apare, așa că Warren devine o unealtă de prevenție la nivelul școlii.

### 3. Operatori de telefonie

Orange, Vodafone și Digi vând deja servicii de control parental ca opțiuni la abonamentele de familie. Warren poate fi o opțiune de câțiva lei pe lună, inclusă în abonament: un canal de distribuție gata făcut, fără marketing propriu.

### 4. „Sponsorizează o familie”

- Cine plătește abonamentul poate sponsoriza încă o familie care nu și-l permite.
- Susținătorii, cum ar fi părinți, profesori sau companii, contribuie lunar prin Patreon sau Open Collective și primesc **rapoarte de impact**: câte familii au fost ajutate și ce tendințe au apărut la nivel național.

### 5. Clasificatorul open-source

- Codul care rulează pe telefon este public, așa că oricine poate verifica că datele chiar nu pleacă de pe dispozitiv. E cel mai puternic argument de încredere posibil.
- Proiectul primește donații prin GitHub Sponsors sau Open Collective.
- Comunitatea poate contribui cu liste de cuvinte cheie și tipare de risc în limba română.
- Serviciul de alerte și aplicația părintelui pot rămâne partea plătită.

### 6. Granturi și parteneriate

- **Programe europene** pentru siguranța online a copiilor, cum e rețeaua Safer Internet.
- **ONG-uri:** în România, Salvați Copiii coordonează programul *Ora de Net*. Un parteneriat aduce credibilitate și acces la școli.
- **Beneficiu pentru angajați:** companiile oferă Warren familiilor angajaților, așa cum oferă deja abonamente la aplicații de sănătate mintală.
