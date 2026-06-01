package com.custom.ringtone.music.sounds

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.window.Dialog
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.custom.ringtone.music.sounds.util.NetworkMonitor
import com.custom.ringtone.music.sounds.navigation.AppNavigation
import com.custom.ringtone.music.sounds.ui.theme.RingtoneTheme
import com.custom.ringtone.music.sounds.components.NoticeCard
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.BLACK),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.BLACK),
        )

        val networkMonitor = NetworkMonitor(applicationContext)
        setContent {
            RingtoneTheme {
                val isOnline by networkMonitor.isOnline.collectAsState(initial = true)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black)
                ) {
                    AppNavigation(isOnline)
                    if (!isOnline) {
                        Dialog(
                            onDismissRequest = { }
                        ) {
                            NoticeCard(
                                title = stringResource(R.string.connection_timeout),
                                description = stringResource(R.string.connection_timeout_description),
                                buttonTitle = stringResource(R.string.button_time_out),
                                onClick = { },
                                painter = painterResource(id = R.drawable.network_notification),
                            )
                        }
                    }
                }
            }
        }
    }
}