package ro.warren.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.compose.runtime.saveable.rememberSaveable
import ro.warren.model.Role
import ro.warren.ui.WarrenTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as WarrenApplication).container
        openChildFrom(intent)
        setContent {
            WarrenTheme {
                Scaffold { padding ->
                    Column(Modifier.padding(padding)) { WarrenNavigation(container) }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        openChildFrom(intent)
    }

    /** Apăsarea pe o notificare deschide raportul copilului ei (după PIN). */
    private fun openChildFrom(intent: Intent?) {
        val pairId = intent?.getStringExtra(ParentNotifier.EXTRA_CHILD) ?: return
        (application as WarrenApplication).container.parentHub.requestedChild.value = pairId
    }
}

/**
 * Rol → PIN (o singură dată, la configurare) → asociere prin QR → ecranul principal.
 * Pe telefonul părintelui, PIN-ul se cere la fiecare deschidere: și după repornire,
 * și când aplicația revine din fundal după mai mult de [RELOCK_AFTER_MILLIS].
 */
/** Cât poate sta aplicația părintelui în fundal fără să ceară din nou PIN-ul. */
private const val RELOCK_AFTER_MILLIS = 30_000L

@Composable
private fun WarrenNavigation(container: AppContainer) {
    val settings = container.settings
    var role by remember { mutableStateOf(settings.role) }
    var pendingRole by remember { mutableStateOf<Role?>(null) }
    var parentUnlocked by rememberSaveable { mutableStateOf(false) }
    var paired by remember { mutableStateOf(settings.isPaired) }
    var leftAt by rememberSaveable { mutableStateOf(0L) }

    LifecycleResumeEffect(Unit) {
        if (leftAt > 0 && System.currentTimeMillis() - leftAt > RELOCK_AFTER_MILLIS) parentUnlocked = false
        leftAt = 0L
        onPauseOrDispose { leftAt = System.currentTimeMillis() }
    }

    val setupRole = pendingRole ?: role?.takeIf { !settings.hasParentPin() }
    when {
        setupRole != null -> CreatePinScreen(
            role = setupRole,
            onCreated = { pin ->
                settings.setParentPin(pin)
                settings.role = setupRole
                role = setupRole
                pendingRole = null
                parentUnlocked = true
            },
            onCancel = { pendingRole = null; settings.role = null; role = null },
        )
        role == null -> RoleSelection { pendingRole = it }
        role == Role.PARENT && !parentUnlocked -> UnlockScreen(
            title = "Introdu PIN-ul",
            subtitle = "Raportul despre copilul tău e protejat cu PIN-ul tău.",
            attempts = container.pinAttempts,
            check = settings::checkParentPin,
            onUnlocked = { parentUnlocked = true },
        )
        !paired -> PairingFlow(role!!, container) { paired = true }
        role == Role.PARENT -> ParentHome(
            container,
            onReset = {
                container.parentHub.clear()
                container.ai.setEnabled(false)
                settings.reset()
                role = null; parentUnlocked = false; paired = false
            },
        )
        else -> ChildFlow(
            container,
            onReset = { container.ai.setEnabled(false); settings.reset(); role = null; parentUnlocked = false; paired = false },
        )
    }
}

/** Alegerea rolului, o singură dată, la prima pornire. */
@Composable
private fun RoleSelection(onChosen: (Role) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, alignment = androidx.compose.ui.Alignment.CenterVertically),
    ) {
        Text("Bun venit în Warren", style = MaterialTheme.typography.headlineMedium)
        Text("Al cui este acest telefon?", style = MaterialTheme.typography.bodyLarge)
        Button(onClick = { onChosen(Role.PARENT) }, modifier = Modifier.fillMaxWidth()) { Text("Sunt părintele") }
        OutlinedButton(onClick = { onChosen(Role.CHILD) }, modifier = Modifier.fillMaxWidth()) { Text("E telefonul copilului") }
    }
}
