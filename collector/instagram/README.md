# collector:instagram

**Responsabil: Gabone** · branch: `collector/instagram` · stare: **funcțional, verificat pe telefon** (doar Reels)

Transformă un ecran **Instagram Reels** într-o postare (`ContentItem`). Feed-ul principal, profilurile, căutarea și mesajele nu produc postări.

Contractul și modul de lucru sunt identice cu [`collector:tiktok`](../tiktok/README.md).

## Cum e construit

| Fișier | Ce conține |
|---|---|
| [`InstagramLayout.kt`](src/main/kotlin/ro/warren/collector/instagram/InstagramLayout.kt) | tot ce e specific Instagram: cum recunoaștem Reels și unde sunt câmpurile. **Când Instagram face un update, aici se repară.** |
| [`InstagramReelsParser.kt`](src/main/kotlin/ro/warren/collector/instagram/InstagramReelsParser.kt) | parserul: un `LayoutParser` din [`collector:common`](../common/) cu layout-ul de mai sus |
| [`InstagramReelsParserTest.kt`](src/test/kotlin/ro/warren/collector/instagram/InstagramReelsParserTest.kt) | teste pe arbori copiați după ecrane reale |

## Note despre versiunea Instagram testată

Testat pe Instagram din decembrie 2026, Pixel 7 Pro, telefon în engleză.

| Câmp | Cum îl găsim |
|---|---|
| e ecran de Reels? | există `:id/clips_viewer_view_pager` și `:id/clips_author_username` |
| zona Reel-ului curent | stratul `:id/clips_item_overlay_component` care conține autorul |
| creator | primul cuvânt din `:id/clips_author_username`: fără „, Verified” și, la colaborări („a and b”), doar autorul principal |
| descriere + hashtag-uri | primul text din interiorul lui `:id/clips_caption_component` |
| sunet | lipsește: butonul arată doar „Audio” |

Ecrane care nu produc postări: feed-ul principal (`row_feed_*`), profilurile, căutarea, Reel-ul încă neîncărcat (fără autor) și reclamele (un text „Ad” în stratul Reel-ului).

Cazuri speciale:
- **Descrierea e trunchiată de Instagram** și se termină cu „ …”. Hashtag-urile de la finalul unei descrieri lungi se pot pierde.
- Uneori, în locul descrierii, apare doar butonul „See more”. Îl tratăm ca descriere lipsă.
- În timpul derulării, o reclamă vecină rămâne vizibilă pe jumătate. De aceea reclamele se verifică doar în stratul Reel-ului curent (`skipPost`), nu pe tot ecranul.
- Deasupra autorului poate apărea „<prieten> liked this reel”. E în afara descrierii și nu îl citim.
- Textele în română („Verificat”, „Reclamă”, „Vezi mai mult”) sunt presupuse, nu verificate.
