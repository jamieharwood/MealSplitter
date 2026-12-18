package com.iharwood.mealsplitter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.iharwood.mealsplitter.ui.AboutScreen
import com.iharwood.mealsplitter.ui.SplitterScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                var showAbout by rememberSaveable { mutableStateOf(false) }
                // The splitter stays composed under About so its ViewModel (and what was typed) is kept.
                SplitterScreen(onAbout = { showAbout = true })
                if (showAbout) {
                    BackHandler { showAbout = false }
                    AboutScreen(onDone = { showAbout = false })
                }
            }
        }
    }
}
