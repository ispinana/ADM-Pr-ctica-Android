
package edu.ucam.mangateka

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import edu.ucam.mangateka.ui.theme.MangatekaTheme
import edu.ucam.mangateka.ui.auth.AuthTestScreen
import dagger.hilt.android.AndroidEntryPoint
import edu.ucam.mangateka.navigation.NavigationWrapper

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            MangatekaTheme {
                // HomeScreen()
                // AuthTestScreen() // PRUEBA DE LOGIN Y REGISTRO
                NavigationWrapper()
            }
        }
    }
}
