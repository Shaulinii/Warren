package ro.warren.feature.pairing

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning

private sealed interface ScanState {
    data object Idle : ScanState
    data object Scanning : ScanState
    data class Paired(val payload: PairingPayload) : ScanState
    data object Invalid : ScanState
    data class Failed(val message: String) : ScanState
}

/**
 * Ecranul de asociere pe telefonul copilului: scanează codul QR al părintelui
 * prin Google Play Services Code Scanner (fără permisiune de cameră).
 */
@Composable
fun ChildPairingScreen(
    onPaired: (PairingPayload) -> Unit,
    showDemoButton: Boolean = false,
) {
    val context = LocalContext.current
    var state by remember { mutableStateOf<ScanState>(ScanState.Idle) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, alignment = Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        when (val current = state) {
            is ScanState.Paired -> {
                Text(
                    text = "Asociat cu telefonul părintelui",
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center,
                )
                Button(
                    onClick = { onPaired(current.payload) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Continuă")
                }
            }

            else -> {
                Text(
                    text = "Asociază telefonul",
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "Deschide codul QR pe telefonul părintelui și scanează-l de aici.",
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                )
                Button(
                    onClick = {
                        state = ScanState.Scanning
                        val scanner = GmsBarcodeScanning.getClient(
                            context,
                            GmsBarcodeScannerOptions.Builder()
                                .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
                                .build(),
                        )
                        scanner.startScan()
                            .addOnSuccessListener { barcode ->
                                state = PairingPayload.decode(barcode.rawValue ?: "")
                                    ?.let { ScanState.Paired(it) }
                                    ?: ScanState.Invalid
                            }
                            .addOnCanceledListener { state = ScanState.Idle }
                            .addOnFailureListener { error ->
                                state = ScanState.Failed(error.message ?: "Scanarea nu a mers")
                            }
                    },
                    enabled = current !is ScanState.Scanning,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Scanează codul părintelui")
                }

                when (current) {
                    is ScanState.Invalid -> Text(
                        text = "Codul nu e de la Warren, încearcă din nou",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center,
                    )

                    is ScanState.Failed -> Text(
                        text = "Scanarea nu a mers: ${current.message}. Încearcă din nou (prima scanare necesită conexiune la internet).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center,
                    )

                    else -> Unit
                }

                if (showDemoButton) {
                    OutlinedButton(
                        onClick = { onPaired(PairingPayload.demo()) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Demo: asociază fără cameră")
                    }
                }
            }
        }
    }
}
