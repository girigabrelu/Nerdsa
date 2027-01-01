package com.nerpy.dsa

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.nerpy.dsa.runner.PythonRunnerClient
import com.nerpy.dsa.ui.navigation.NerpyNavGraph
import com.nerpy.dsa.ui.theme.NerpyBg
import com.nerpy.dsa.ui.theme.NerpyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                Color.parseColor("#F8F9FB"),
                Color.parseColor("#F8F9FB")
            ),
            navigationBarStyle = SystemBarStyle.light(
                Color.parseColor("#F8F9FB"),
                Color.parseColor("#F8F9FB")
            )
        )
        setContent {
            val runnerClient = remember { PythonRunnerClient(applicationContext) }
            NerpyTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = NerpyBg) {
                    NerpyNavGraph(runnerClient = runnerClient)
                }
            }
        }
    }
}
