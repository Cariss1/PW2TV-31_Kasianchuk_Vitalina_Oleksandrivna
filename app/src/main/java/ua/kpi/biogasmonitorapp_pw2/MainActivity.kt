package ua.kpi.biogasmonitorapp_pw2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import ua.kpi.biogasmonitorapp_pw2.navigation.BiogasAppNavigation
import ua.kpi.biogasmonitorapp_pw2.ui.theme.BiogasMonitorApp_PW2Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BiogasMonitorApp_PW2Theme {
                BiogasAppNavigation()
            }
        }
    }
}