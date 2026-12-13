# feature:transport: transportul alertelor

Implementează `AlertTransport`: mută plicuri criptate (`EncryptedEnvelope`) între telefoane, fără să le poată citi.

- `ParentMessageCodec` transformă un `ParentMessage` în octeți și înapoi, înainte de criptare. **Funcțional**, cu teste. O zi are forma `DAY <dată> <total> <riscuri> <subiecte> <platforme> <postări după 22> <varietate> <câte postări în fiecare oră, 0–23>`. Din numărătoarea pe ore, părintele își alege singur ora târzie. Codecul citește și formatele vechi, cu 5 sau 8 câmpuri. O cerere a copilului are forma `REQUEST <HELP|TALK|MOOD> <milisecunde>[ <stare>]`; starea e obligatorie doar la `MOOD`.
- `InMemoryTransport` funcționează doar în același proces. **Funcțional.** Demo-ul îl folosește ca să treacă raportul criptat de la „copil” la „părinte” pe același telefon.
- `RelayTransport` trece prin [server/relay](../../server/relay/README.md): `send` face POST, `receive` întreabă releul la 2 secunde, `announceJoined`/`isJoined` anunță scanarea codului QR. Cererile HTTP stau în spatele `RelayHttp`, ca testele să ruleze fără rețea. **Funcțional**, cu teste.
