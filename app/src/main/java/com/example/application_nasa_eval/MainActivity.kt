package com.example.application_nasa_eval

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.application_nasa_eval.presentation.ui.screens.ApodScreen
import com.example.application_nasa_eval.ui.theme.Application_NASA_EvalTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Application_NASA_EvalTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ApodScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
