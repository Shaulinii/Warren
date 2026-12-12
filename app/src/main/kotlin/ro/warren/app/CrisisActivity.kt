package ro.warren.app

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.material3.Scaffold
import ro.warren.feature.child.CrisisScreen
import ro.warren.ui.WarrenTheme

/** Ecranul de criză, separat de MainActivity ca să poată apărea peste TikTok. */
class CrisisActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WarrenTheme {
                Scaffold { padding -> Box(Modifier.padding(padding)) { CrisisScreen(onClose = ::finish) } }
            }
        }
    }

    companion object {
        fun intent(context: Context) = Intent(context, CrisisActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
    }
}
