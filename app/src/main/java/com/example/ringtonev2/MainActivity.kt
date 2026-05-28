package com.example.ringtonev2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.ringtonev2.util.NetworkMonitor
import com.example.ringtonev2.navigation.AppNavigation
import com.example.ringtonev2.ui.theme.RingtoneTheme
import com.example.ringtonev2.components.NoticeCard
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val networkMonitor = NetworkMonitor(applicationContext)
        setContent {
            RingtoneTheme {
                val isOnline by networkMonitor.isOnline.collectAsState(initial = true)
                Box(
                    modifier = Modifier.fillMaxSize()
                ) {
                    AppNavigation()
                    if (!isOnline) {
                        NoticeCard(
                            title = stringResource(R.string.connection_timeout),
                            description = stringResource(R.string.connection_timeout_description),
                            buttonTitle = stringResource(R.string.button_time_out),
                            onClick = { },
                            painter = painterResource(id = R.drawable.network_notification),
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                }
            }
        }
    }
}