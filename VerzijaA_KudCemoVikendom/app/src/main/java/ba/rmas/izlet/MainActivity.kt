package ba.rmas.izlet

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import ba.rmas.izlet.ui.AppNavHost
import ba.rmas.izlet.ui.common.IzletTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            IzletTheme {
                AppNavHost()
            }
        }
    }
}
