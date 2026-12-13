# core:data: stocarea locală

- `RoomContentRepository` implementează `ContentRepository`: postările clasificate, cu amprenta ca cheie primară, deci fără duplicate, și rezumatele zilnice. În plus, `deleteByCreators` scoate istoricul demo (după creatorii inventați), fără să atingă datele reale.
- `SettingsStore` păstrează rolul, hash-ul PIN-ului părintelui, vârsta copilului, vizibilitatea, dacă analiza AI e pornită (`aiEnabled`), designul ales după vârstă (`ageTier`), ora ultimului mesaj trimis (`lastSentAtMillis`), starea zilei (`mood`, valabilă doar azi) și datele perechii QR (`pairId`, `pendingPairId`, `peerPublicKey`, `ownPublicKey`, `ownPrivateKey`). `reset()` le șterge pe toate.

Datele stau doar pe telefonul pe care au fost create. Stare: **funcțional**.

## `ParentProfileStore` (telefonul părintelui)

Ține numele părintelui, copiii asociați (`pairId`, nume și vârstă, pe care părintele le poate corecta cu `renameChild` și `setChildAge`), preferința pentru notificările de derivă, istoricul notificărilor (fără duplicate, cel mult 50), ora târzie aleasă pentru fiecare copil și ce a marcat părintele ca rezolvat (`handledAt`, `markHandled`). Perechea veche din `SettingsStore.pairId` devine automat primul copil, „Copilul meu”. Totul stă doar pe telefonul părintelui.
