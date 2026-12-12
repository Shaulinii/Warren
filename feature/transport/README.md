# feature:transport: transportul alertelor

Implementează `AlertTransport`: mută plicuri criptate (`EncryptedEnvelope`) între telefoane, fără să le poată citi.

- `InMemoryTransport` funcționează doar în același proces. **Funcțional.**
- `RelayTransport` va trece prin [server/relay](../../server/relay/README.md). **Planificat.**
