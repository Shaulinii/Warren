# feature:transport: transportul alertelor

Implementează `AlertTransport`: mută plicuri criptate (`EncryptedEnvelope`) între telefoane, fără să le poată citi.

- `ParentMessageCodec` transformă un `ParentMessage` în octeți și înapoi, înainte de criptare. **Funcțional**, cu teste.
- `InMemoryTransport` funcționează doar în același proces. **Funcțional.** Demo-ul îl folosește ca să treacă raportul criptat de la „copil” la „părinte” pe același telefon.
- `RelayTransport` va trece prin [server/relay](../../server/relay/README.md). **Planificat.**
