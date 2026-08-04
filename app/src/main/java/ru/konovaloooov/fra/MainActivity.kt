package ru.konovaloooov.fra

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import ru.konovaloooov.fra.ui.theme.FraTheme
import dagger.hilt.android.AndroidEntryPoint
import ru.konovaloooov.fra.presentation.ui.navigation.FraApp

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FraTheme {
                    FraApp()
            }
        }
    }
}
