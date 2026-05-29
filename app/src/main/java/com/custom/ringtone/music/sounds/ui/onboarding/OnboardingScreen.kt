package com.custom.ringtone.music.sounds.ui.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.custom.ringtone.music.sounds.ui.theme.AppTypography
import com.custom.ringtone.music.sounds.ui.theme.BackgroundSecondary
import com.custom.ringtone.music.sounds.ui.theme.ContentBrand
import com.custom.ringtone.music.sounds.ui.theme.ContentSubtlest
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(
    onDone: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val datastoreManager = remember { DataStoreManager(context) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        Image(
            painter = painterResource(R.drawable.bg_ob),
            contentDescription = null,
            modifier = Modifier.fillMaxWidth(),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(20.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = stringResource(R.string.slogan),
                color = ContentBrand,
                style = AppTypography.headlineSmall.copy(
                    fontSize = 28.sp,
                    fontWeight = FontWeight.W700
                ),
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.onboarding_text),
                color = ContentSubtlest,
                style = AppTypography.bodyMedium.copy(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.W500
                ),
            )
            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    scope.launch {
                        datastoreManager.setOnboardingShown()
                        onDone()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BackgroundSecondary),
                shape = RoundedCornerShape(100.dp)
            ) {
                Text(
                    text = stringResource(R.string.get_started),
                    color = Color.Black,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.W600
                )
            }
        }
    }
}
