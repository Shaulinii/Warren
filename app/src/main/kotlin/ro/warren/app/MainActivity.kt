package ro.warren.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.SystemBarStyle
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.compose.runtime.saveable.rememberSaveable
import ro.warren.model.Role
import ro.warren.ui.PlayfulScreens
import ro.warren.ui.WarrenBackground
import ro.warren.ui.WarrenTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Tema e mereu luminoasă, deci și iconițele din bara de sus și de jos rămân închise la culoare,
        // chiar dacă telefonul e pe modul întunecat. Altfel ar fi albe pe fundal deschis.
        val lightBars = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = lightBars, navigationBarStyle = lightBars)
        val container = (application as WarrenApplication).container
        openChildFrom(intent)
        setContent {
            WarrenTheme {
                // Cerculețele calde din „Lumea lui Kit”, în spatele tuturor ecranelor.
                WarrenBackground {
                    Scaffold(containerColor = Color.Transparent) { padding ->
                        Column(Modifier.padding(padding)) { WarrenNavigation(container) }
                    }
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
    val stage = when {
        setupRole != null -> Stage.Setup(setupRole)
        role == null -> Stage.ChooseRole
        role == Role.PARENT && !parentUnlocked -> Stage.Locked
        !paired -> Stage.Pairing(role!!)
        role == Role.PARENT -> Stage.Parent
        else -> Stage.Child
    }
    // Fiecare pas al aplicației intră cu aceeași animație jucăușă (pop + fade).
    PlayfulScreens(stage, depth = { it.depth }) { current ->
        when (current) {
            is Stage.Setup -> CreatePinScreen(
                role = current.role,
                onCreated = { pin ->
                    settings.setParentPin(pin)
                    settings.role = current.role
                    role = current.role
                    pendingRole = null
                    parentUnlocked = true
                },
                onCancel = { pendingRole = null; settings.role = null; role = null },
            )
            Stage.ChooseRole -> RoleSelection { pendingRole = it }
            Stage.Locked -> UnlockScreen(
                title = "Introdu PIN-ul",
                subtitle = "Raportul despre copilul tău e protejat cu PIN-ul tău.",
                attempts = container.pinAttempts,
                check = settings::checkParentPin,
                onUnlocked = { parentUnlocked = true },
            )
            is Stage.Pairing -> PairingFlow(current.role, container) { paired = true }
            Stage.Parent -> ParentHome(
                container,
                onReset = {
                    container.parentHub.clear()
                    container.ai.setEnabled(false)
                    settings.reset()
                    role = null; parentUnlocked = false; paired = false
                },
            )
            Stage.Child -> ChildFlow(
                container,
                onReset = { container.ai.setEnabled(false); settings.reset(); role = null; parentUnlocked = false; paired = false },
            )
        }
    }
}

/** Pașii aplicației, în ordine: alegerea rolului, PIN-ul, asocierea, apoi ecranul principal. */
private sealed class Stage(val depth: Int) {
    data object ChooseRole : Stage(0)
    data class Setup(val role: Role) : Stage(1)
    data object Locked : Stage(1)
    data class Pairing(val role: Role) : Stage(2)
    data object Parent : Stage(3)
    data object Child : Stage(3)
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
