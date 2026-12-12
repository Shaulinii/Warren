package ro.warren.app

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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import ro.warren.collector.CollectorStatus
import ro.warren.feature.child.ChildHomeScreen
import ro.warren.feature.parent.ParentHomeScreen
import ro.warren.feature.parent.ParentReport
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ro.warren.model.RiskCategory
import ro.warren.model.Role
import ro.warren.model.WarrenAlert
import ro.warren.ui.WarrenTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as WarrenApplication).container
        setContent {
            WarrenTheme {
                Scaffold { padding ->
                    var role by remember { mutableStateOf(container.settings.role) }
                    Column(Modifier.padding(padding)) {
                        when (role) {
                            null -> RoleSelection { chosen ->
                                container.settings.role = chosen
                                role = chosen
                            }
                            Role.PARENT -> ParentHome(container)
                            Role.CHILD -> ChildHome(container)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ParentHome(container: AppContainer) {
    val scope = rememberCoroutineScope()
    var report by remember { mutableStateOf<ParentReport?>(null) }
    var loading by remember { mutableStateOf(false) }
    ParentHomeScreen(
        report = report,
        loading = loading,
        onLoadDemo = {
            loading = true
            scope.launch {
                report = withContext(Dispatchers.Default) { container.buildDemoReport() }
                loading = false
            }
        },
        onClear = { report = null },
    )
}

@Composable
private fun ChildHome(container: AppContainer) {
    val context = LocalContext.current
    var enabled by remember { mutableStateOf(CollectorStatus.isEnabled(context)) }
    // Verificăm din nou când utilizatorul se întoarce din setările de accesibilitate.
    LifecycleResumeEffect(Unit) {
        enabled = CollectorStatus.isEnabled(context)
        onPauseOrDispose { }
    }
    ChildHomeScreen(
        collectorEnabled = enabled,
        onEnableCollector = { CollectorStatus.openSettings(context) },
        onSimulateSevereSignal = if (BuildConfig.DEBUG) {
            { container.severeSignals.handle(WarrenAlert.SevereSignal(RiskCategory.SELF_HARM, System.currentTimeMillis()), force = true) }
        } else null,
    )
}

/** Alegerea rolului, o singură dată, la prima pornire. TODO: PIN-ul părintelui și asocierea prin QR. */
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
