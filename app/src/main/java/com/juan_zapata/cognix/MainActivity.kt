package com.juan_zapata.cognix

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.juan_zapata.cognix.ui.navigation.CognixNavGraph
import com.juan_zapata.cognix.ui.theme.CognixTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val preferencesRepository = CognixApplication.container.preferencesRepository
        
        setContent {
            val isDarkMode by preferencesRepository.isDarkMode.collectAsState(initial = isSystemInDarkTheme())
            
            CognixTheme(darkTheme = isDarkMode) {
                CognixNavGraph()
            }
        }
    }
}
