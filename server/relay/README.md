# server/relay: serverul-releu

**Planificat.** Nu face încă parte din build.

Un server minimal care mută plicuri criptate de la telefonul copilului la telefonul părintelui. Nu le poate citi, pentru că nu are cheile.

Contractul (propunere):

| Metodă | Cale | Corp |
|---|---|---|
| `POST` | `/pairs/{pairId}/messages` | octeții criptați (`EncryptedEnvelope.ciphertext`) |
| `GET` | `/pairs/{pairId}/messages?after={id}` | lista mesajelor noi, tot criptate |

Serverul păstrează mesajele cel mult câteva zile și nu stochează nimic altceva. Pe Android, `RelayTransport` din `feature:transport` va implementa `AlertTransport` peste aceste două rute.
