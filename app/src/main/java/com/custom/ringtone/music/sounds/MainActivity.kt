package com.custom.ringtone.music.sounds

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
class MainActivity : AppCompatActivity() {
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
                var showConnectionTimeout by remember { mutableStateOf(false) }

                LaunchedEffect(isOnline) {
                    showConnectionTimeout = !isOnline
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black)
                ) {
                    AppNavigation()
                    if (showConnectionTimeout) {
                        Dialog(
                            onDismissRequest = { showConnectionTimeout = false }
                        ) {
                            NoticeCard(
                                title = stringResource(R.string.connection_timeout),
                                description = stringResource(R.string.connection_timeout_description),
                                buttonTitle = stringResource(R.string.button_time_out),
                                onClick = { showConnectionTimeout = false },
                                painter = painterResource(id = R.drawable.network_notification),
                            )
                        }
                    }
                }
            }
        }
    }
}