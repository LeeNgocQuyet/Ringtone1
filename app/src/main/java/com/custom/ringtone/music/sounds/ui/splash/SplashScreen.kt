package com.custom.ringtone.music.sounds.ui.splash

import com.custom.ringtone.music.sounds.ui.theme.*

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.custom.ringtone.music.sounds.R
import com.custom.ringtone.music.sounds.data.datastore.DataStoreManager
import com.custom.ringtone.music.sounds.ui.theme.ContentBrand
import com.custom.ringtone.music.sounds.ui.theme.ContentSubtlest
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onOnboarding: () -> Unit,
    onMain: () -> Unit,
) {
    val context = LocalContext.current
    val datastoreManager = DataStoreManager(context)

    val isOnboardingShown by datastoreManager.onboardingShownFlow
        .collectAsState(initial = false)

    LaunchedEffect(isOnboardingShown) {
        delay(2000)
        if (isOnboardingShown) {
            onMain()
        } else {
            onOnboarding()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Black)
    ) {
        Image(
            painter = painterResource(R.drawable.bg_semicircle_left),
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.45f)
                .blur(radius = 120.dp),
            contentScale = ContentScale.Crop,
        )

        Image(
            painter = painterResource(R.drawable.bg_semicircle_right),
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.55f)
                .blur(radius = 120.dp),
            contentScale = ContentScale.Crop,
        )

        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(R.drawable.ic_app_icon),
                contentDescription = stringResource(R.string.app_name),
                modifier = Modifier
                    .size(120.dp)
                    .clip(RoundedCornerShape(28.dp)),
                contentScale = ContentScale.Crop,
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = stringResource(R.string.app_name),
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 64.dp)
                .padding(horizontal = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = Accent,
                trackColor = ContentBrand
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.This_action_may_contain_ads),
                color = ContentSubtlest,
                fontSize = 12.sp
            )
        }
    }
}

