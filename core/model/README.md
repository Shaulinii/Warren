# core:model: contractul dintre module

Tipurile de date și interfețele prin care comunică toate modulele. Kotlin pur, fără Android, fără logică grea.

| Fișier | Conține |
|---|---|
| `Content.kt` | `ContentItem` (o postare, doar text), `Platform`, `Hashtags` |
| `Collector.kt` | `ScreenNode`, `PlatformParser`, `ContentSink` |
| `Classification.kt` | `Topic`, `RiskCategory` (inclusiv `EXTREMISM`), `Severity`, `Classification`, `Classifier` |
| `Analysis.kt` | `DailySummary` (cu platforme, numărătoarea pe ore 0–23, postări după ora 22 și varietatea feed-ului), `Baseline`, `WarrenAlert`, `DriftDetector` |
| `FeedStats.kt` | calculul rezumatului zilnic: platforme, ore, ore târzii implicite (22–6), varietatea (entropia subiectelor, 0–1) |
| `LateNight.kt` | de la ce oră e „noaptea târziu” pentru un copil: implicit după vârstă (21:00 până la 12 ani, 22:00 de la 13, după recomandările de somn AAP/AASM), oricare altă oră aleasă de părinte, sau oprită (testat) |
| `Storage.kt` | `ContentRepository` |
| `Transport.kt` | `ParentMessage` (inclusiv `ChildRequest`: ajutor, vorbă, starea zilei), `ChildRequestKind`, `ChildMood`, `EncryptedEnvelope`, `E2eCipher`, `AlertTransport` |
| `Settings.kt` | `Role`, `ChildVisibility`, `AgeTier` (sub 11 ani / de la 11 ani) |

**O schimbare aici afectează pe toată lumea.** Se discută înainte cu echipa.
