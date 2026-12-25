package com.college26.app.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.college26.app.di.AppApplication
import com.college26.app.ui.navigation.CollegeNavGraph
import com.college26.app.ui.theme.CollegeTheme

class MainActivity : ComponentActivity() {

    private val container: com.college26.app.di.AppContainer by lazy {
        (application as AppApplication).container
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CollegeTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = androidx.compose.material3.MaterialTheme.colorScheme.background
                ) {
                    CollegeNavGraph(container)
                }
            }
        }
    }
}
