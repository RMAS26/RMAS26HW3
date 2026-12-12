package ba.rmas.novcanik

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import ba.rmas.novcanik.ui.AppNavHost
import ba.rmas.novcanik.ui.common.NovcanikTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NovcanikTheme {
                AppNavHost()
            }
        }
    }
}
