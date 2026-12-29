package io.github.tanushri18.useby

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import io.github.tanushri18.useby.ui.pantry.PantryScreen
import io.github.tanushri18.useby.ui.theme.UseByTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            UseByTheme {
                PantryScreen()
            }
        }
    }
}
