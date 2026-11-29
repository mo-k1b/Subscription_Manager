package com.example.submanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.example.submanager.data.db.AppDatabase
import com.example.submanager.ui.navigation.AppNavigation
import com.example.submanager.ui.theme.SubscriptionManagerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = AppDatabase.getInstance(applicationContext)

        setContent {
            SubscriptionManagerTheme {
                AppNavigation(
                    db = db,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
