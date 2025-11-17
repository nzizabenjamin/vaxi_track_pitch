package com.finalprojectgroupae.immunization

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.finalprojectgroupae.immunization.ui.navigation.ImmunizationNavHost
import com.finalprojectgroupae.immunization.ui.theme.FinalProjectTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FinalProjectTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ImmunizationApp()
                }
            }
        }
    }
}

@Composable
fun ImmunizationApp() {
    val navController = rememberNavController()
    ImmunizationNavHost(navController = navController)
}

