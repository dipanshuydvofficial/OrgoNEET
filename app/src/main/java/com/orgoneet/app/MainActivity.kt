package com.orgoneet.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.orgoneet.app.ui.navigation.OrgoNeetRoot
import com.orgoneet.app.ui.theme.OrgoNEETTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as OrgoNeetApp
        setContent {
            val session by app.sessionManager.session.collectAsState()
            OrgoNEETTheme(darkTheme = session.isDarkMode) {
                OrgoNeetRoot(
                    repository = app.repository,
                    sessionManager = app.sessionManager
                )
            }
        }
    }
}
