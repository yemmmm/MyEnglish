package com.example.myenglish

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import com.example.myenglish.core.navigation.MyEnglishNavGraph
import com.example.myenglish.ui.theme.MyEnglishTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * Main Activity for MyEnglish application
 * Uses Hilt for dependency injection and Jetpack Compose for UI
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyEnglishTheme {
                MyEnglishApp()
            }
        }
    }
}

@Composable
fun MyEnglishApp() {
    MaterialTheme {
        MyEnglishNavGraph()
    }
}
