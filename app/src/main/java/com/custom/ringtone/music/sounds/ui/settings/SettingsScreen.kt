package com.custom.ringtone.music.sounds.ui.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.custom.ringtone.music.sounds.BuildConfig
import com.custom.ringtone.music.sounds.R
import com.custom.ringtone.music.sounds.util.openFeedbackEmail
import com.custom.ringtone.music.sounds.util.openPlayStoreListing
import com.custom.ringtone.music.sounds.util.openPrivacyPolicy
// import com.custom.ringtone.music.sounds.util.openTermsOfUse
import com.custom.ringtone.music.sounds.util.shareApp
import com.custom.ringtone.music.sounds.components.BackNavigationIconButton
import com.custom.ringtone.music.sounds.components.RatingUsDialog
import com.custom.ringtone.music.sounds.ui.language.LanguageManager
import com.custom.ringtone.music.sounds.ui.language.LanguageViewModel
import com.custom.ringtone.music.sounds.ui.theme.AppTypography
import com.custom.ringtone.music.sounds.ui.theme.ContentDefault

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onOpenLanguage: () -> Unit,
    viewModel: LanguageViewModel = viewModel()
) {
    val context = LocalContext.current
    val currentLanguage by viewModel.currentLanguage.collectAsState()
    var showRatingDialog by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        containerColor = Color.Black,
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Black
                ),
                navigationIcon = {
                    BackNavigationIconButton(onClick = onBack)
                },
                title = {
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = AppTypography.titleMedium.copy(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.W500,
                        ),
                        color = ContentDefault
                    )
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // General Settings Section
            SettingsSection {
                SettingItem(
                    painter = painterResource(R.drawable.ic_language),
                    title = stringResource(R.string.settings_language),
                    subtitle = LanguageManager.getLanguageName(currentLanguage),
                    onClick = onOpenLanguage
                )
                SettingItem(
                    painter = painterResource(R.drawable.ic_rating_us),
                    title = stringResource(R.string.settings_rating_us),
                    onClick = { showRatingDialog = true }
                )
                SettingItem(
                    painter = painterResource(R.drawable.ic_feedback),
                    title = stringResource(R.string.settings_feedback),
                    onClick = { openFeedbackEmail(context) },
                    showDivider = false
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Other Settings Section
            SettingsSection {
                SettingItem(
                    painter = painterResource(R.drawable.ic_share_app),
                    title = stringResource(R.string.settings_share_app),
                    onClick = { shareApp(context) }
                )
                // SettingItem(
                //     painter = painterResource(R.drawable.ic_term_of_use),
                //     title = stringResource(R.string.settings_term_of_use),
                //     onClick = { openTermsOfUse(context) }
                // )
                SettingItem(
                    painter = painterResource(R.drawable.ic_privacy_policy),
                    title = stringResource(R.string.settings_privacy_policy),
                    onClick = { openPrivacyPolicy(context) },
                    showDivider = false
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // App Version
            Text(
                text = stringResource(
                    R.string.settings_app_version,
                    BuildConfig.VERSION_NAME
                ),
                color = Color.Gray,
                fontSize = 14.sp,
                modifier = Modifier.padding(bottom = 32.dp)
            )
        }
    }

    if (showRatingDialog) {
        RatingUsDialog(
            onDismiss = { showRatingDialog = false },
            onRate = { rating ->
                showRatingDialog = false
                if (rating >= 4) {
                    openPlayStoreListing(context)
                } else {
                    openFeedbackEmail(context)
                }
            }
        )
    }
}

@Composable
private fun SettingsSection(
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF1A1A1A)
        ),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            content()
        }
    }
}

@Composable
fun SettingItem(
    painter: Painter,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit,
    showDivider: Boolean = true
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painter,
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
                if (subtitle != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = subtitle,
                        color = Color.Gray,
                        fontSize = 14.sp
                    )
                }
            }

            Icon(
                painter = painterResource(R.drawable.ic_arrow_left_right) ,
                contentDescription = null,
                tint = Color.Gray,
                modifier = Modifier.size(20.dp)
            )
        }

        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp),
                thickness = 0.5.dp,
                color = Color.DarkGray.copy(alpha = 0.3f)
            )
        }
    }
}
