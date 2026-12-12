package ro.warren.relay

/**
 * Pornește releul. Portul implicit e 8787; altul se dă ca prim argument.
 *
 * Telefoanele conectate prin USB ajung la el cu `adb reverse tcp:8787 tcp:8787`.
 */
fun main(args: Array<String>) {
    val port = args.firstOrNull()?.toIntOrNull() ?: 8787
    val server = RelayServer(RelayStore(), port)
    server.start()
    println("Releul Warren ascultă pe portul ${server.port}. Vede doar plicuri criptate.")
}
