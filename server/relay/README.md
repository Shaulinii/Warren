# server/relay: serverul-releu

**Funcțional.** Un server minimal (JDK `HttpServer`, fără dependențe noi) care mută plicuri criptate de la telefonul copilului la telefonul părintelui. Nu le poate citi, pentru că nu are cheile. Ține totul în memorie, cel mult 500 de mesaje pe pereche.

## Rute

| Metodă | Cale | Ce face |
|---|---|---|
| `POST` | `/pairs/{pairId}/messages` | primește octeții criptați (`EncryptedEnvelope.ciphertext`), răspunde `201` cu id-ul |
| `GET` | `/pairs/{pairId}/messages?after={id}` | mesajele noi, câte unul pe linie: `id base64` |
| `POST` | `/pairs/{pairId}/joined` | telefonul copilului anunță că a scanat codul QR |
| `GET` | `/pairs/{pairId}/joined` | `yes` / `no`: părintele trece singur mai departe când vede `yes` |
| `GET` | `/` | câte perechi și câte mesaje sunt (pentru demo) |

## Pornire pentru demo

```bash
./gradlew :server:relay:run                      # ascultă pe portul 8787
adb -s <telefon> reverse tcp:8787 tcp:8787       # pe ambele telefoane, prin USB
```

Aplicația folosește implicit `http://127.0.0.1:8787` (prin `adb reverse`). Pe Wi-Fi: `./gradlew installDebug -Pwarren.relayUrl=http://IP-laptop:8787`.

Fișiere: `RelayStore.kt` (memoria), `RelayWire.kt` (formatul pe fir), `RelayServer.kt` (rutele), `Main.kt`. Teste: `RelayServerTest`.
