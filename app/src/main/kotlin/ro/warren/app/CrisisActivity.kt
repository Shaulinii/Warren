package ro.warren.app

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.Scaffold
import ro.warren.feature.child.CrisisScreen
import ro.warren.feature.child.KitCalmScreen
import ro.warren.model.AgeTier
import ro.warren.ui.KidTheme
import ro.warren.ui.WarrenBackground
import ro.warren.ui.WarrenTheme

/** Ecranul de criză, separat de MainActivity ca să poată apărea peste TikTok. */
class CrisisActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Tema e mereu luminoasă, deci și iconițele din bara de sus și de jos rămân închise la culoare,
        // chiar dacă telefonul e pe modul întunecat. Altfel ar fi albe pe fundal deschis.
        val lightBars = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = lightBars, navigationBarStyle = lightBars)
        // Sub 11 ani: ecranul calm al lui Kit, cu un singur buton mare „Sună un adult”.
        val young = (application as WarrenApplication).container.settings.ageTier == AgeTier.YOUNG
        setContent {
            if (young) {
                KidTheme { Calm { KitCalmScreen(onClose = ::finish) } }
            } else {
                WarrenTheme { Calm { CrisisScreen(onClose = ::finish) } }
            }
        }
    }

    /** Fundalul cald cu cerculețe, ca în restul aplicației. */
    @Composable
    private fun Calm(content: @Composable () -> Unit) = WarrenBackground {
        Scaffold(containerColor = Color.Transparent) { padding -> Box(Modifier.padding(padding)) { content() } }
    }

    companion object {
        fun intent(context: Context) = Intent(context, CrisisActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
    }
}
