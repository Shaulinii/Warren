# feature:ai: a doua opinie, cu un model AI de pe telefon

Prinde ce ratează lista de cuvinte: aluzii („nu mai văd niciun rost”), coduri noi, context. Stare: **funcțional, opțional**. Părintele îl pornește din setările cu PIN de pe telefonul copilului.

## Cum funcționează

- Modelul e **EmbeddingGemma 2 (text, 270M)**, rulat prin **MediaPipe Decision Maker** (`com.google.mediapipe:tasks-decision`). Nu generează text. Compară sensul postării cu niște postări-exemplu, câte 2–3 pe categorie de risc și 11 de conținut obișnuit, și întoarce probabilitățile. Exemplele sunt în [`AiCriteria.kt`](src/main/kotlin/ro/warren/ai/AiCriteria.kt).
- Probabilitățile variantelor se adună pe categorii. Un risc contează doar dacă **bate tot conținutul obișnuit adunat** și are cel puțin **30%** (`OnDeviceRiskJudge.DEFAULT_THRESHOLD`).
- Pe cele 30 de postări de test din `AiSelfCheck`, pe Pixel 7 Pro: 14 din 18 riscuri prinse, **0 alarme false** pe 12 postări normale, ~100 ms pe postare. Pragul și variantele au fost alese pe aceleași postări, deci pe un feed real rezultatul poate fi mai slab.
- Regulile de folosire sunt în `AiAssistedClassifier` din [`feature:classifier`](../classifier/README.md):
  - AI-ul vede doar postările la care cuvintele cheie nu au găsit niciun risc;
  - vede doar descrierea și hashtag-urile, nu creatorul;
  - ce găsește e mereu `WATCH`: contează la trend, **nu deschide ecranul de criză**.
- Istoricul demo de 14 zile folosește doar cuvintele cheie, ca alerta să apară mereu în ziua 10.

## Confidențialitate

Textul nu pleacă de pe telefon: modelul rulează local, fără internet. Internetul e folosit o singură dată, ca să descarce modelul.

## Modelul

| | |
|---|---|
| Fișier | `embeddinggemma-2-text-270m.litertlm`, 165 MB, licență Apache 2.0 |
| Sursa | Hugging Face, `litert-community/embeddinggemma-2-text-270m-litert-lm`, fixat la un commit |
| Unde stă | `/sdcard/Android/data/ro.warren/files/` |
| Verificare | mărimea exactă și amprenta SHA-256, altfel nu e încărcat |

- Se descarcă doar pe Wi-Fi (rețea fără limită de date).
- Când părintele oprește analiza, modelul e scos din memorie și șters.
- Fără model, Warren merge exact ca înainte, doar cu cuvinte cheie.

## Fișierele

| Fișier | Ce face |
|---|---|
| `AiModelManager.kt` | pornit/oprit, descărcarea, starea pentru ecranul de setări (`AiState`) |
| `ModelDownloader.kt` | descărcarea pe Wi-Fi și verificarea fișierului |
| `OnDeviceRiskJudge.kt` | încarcă modelul și dă verdictul pentru un text |
| `AiCriteria.kt` | descrierile categoriilor, pentru model |
| `AiSelfCheck.kt` | doar în debug: 30 de postări de test, rezultatul în `adb logcat -s WarrenAI` |

## Testare pe telefon fără descărcare

```bash
adb push embeddinggemma-2-text-270m.litertlm /sdcard/Android/data/ro.warren/files/
```

Apoi pornești analiza din setări: fișierul e găsit și nu se mai descarcă.
