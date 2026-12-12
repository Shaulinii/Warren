# core:data: stocarea locală

- `RoomContentRepository` implementează `ContentRepository`: postările clasificate, cu amprenta ca cheie primară, deci fără duplicate, și rezumatele zilnice. În plus, `deleteByCreators` scoate istoricul demo (după creatorii inventați), fără să atingă datele reale.
- `SettingsStore` păstrează rolul, hash-ul PIN-ului părintelui, vârsta copilului, vizibilitatea, dacă analiza AI e pornită (`aiEnabled`) și datele perechilor QR (`pairId`, `pendingPairId`, `peerPublicKey`, `ownPublicKey`, `ownPrivateKey`, `pairedChildren`, `activeChildPairId`). `reset()` le șterge pe toate.

Datele stau doar pe telefonul pe care au fost create. Stare: **funcțional**.
