# core:model: contractul dintre module

Tipurile de date și interfețele prin care comunică toate modulele. Kotlin pur, fără Android, fără logică grea.

| Fișier | Conține |
|---|---|
| `Content.kt` | `ContentItem` (o postare, doar text), `Platform`, `Hashtags` |
| `Collector.kt` | `ScreenNode`, `PlatformParser`, `ContentSink` |
| `Classification.kt` | `Topic`, `RiskCategory` (inclusiv `EXTREMISM`), `Severity`, `Classification`, `Classifier` |
| `Analysis.kt` | `DailySummary` (cu platforme, postări după ora 22 și varietatea feed-ului), `Baseline`, `WarrenAlert`, `DriftDetector` |
| `FeedStats.kt` | calculul rezumatului zilnic: platforme, ore târzii (22–6), varietatea (entropia subiectelor, 0–1) |
| `Storage.kt` | `ContentRepository` |
| `Transport.kt` | `ParentMessage` (inclusiv `ChildRequest`: ajutor, vorbă, starea zilei), `ChildRequestKind`, `ChildMood`, `EncryptedEnvelope`, `E2eCipher`, `AlertTransport` |
| `Settings.kt` | `Role`, `ChildVisibility`, `AgeTier` (sub 11 ani / de la 11 ani) |

**O schimbare aici afectează pe toată lumea.** Se discută înainte cu echipa.
