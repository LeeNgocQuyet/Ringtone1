package com.custom.ringtone.music.sounds.ui.language

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.custom.ringtone.music.sounds.R
import com.custom.ringtone.music.sounds.components.BackNavigationIconButton
import com.custom.ringtone.music.sounds.ui.language.model.Language
import com.custom.ringtone.music.sounds.ui.theme.AppTypography
import com.custom.ringtone.music.sounds.ui.theme.BackgroundSecondary
import com.custom.ringtone.music.sounds.ui.theme.ContentDefault
import com.custom.ringtone.music.sounds.ui.theme.DarkBackground
import com.custom.ringtone.music.sounds.ui.theme.DarkSurface

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguageScreen(
    onBack: () -> Unit,
    viewModel: LanguageViewModel = viewModel()
) {
    val currentLanguage by viewModel.currentLanguage.collectAsState()
    var selectedLanguage by rememberSaveable { mutableStateOf(currentLanguage) }

    LaunchedEffect(currentLanguage) {
        selectedLanguage = currentLanguage
    }

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground),
                navigationIcon = {
                    BackNavigationIconButton(onClick = onBack)
                },
                title = {
                    Text(
                        text = stringResource(R.string.settings_select_language),
                        style = AppTypography.titleMedium.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = ContentDefault
                    )
                },
                actions = {
                    IconButton(
                        onClick = {
                            viewModel.changeLanguage(selectedLanguage)
                            onBack()
                        }
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_cd_save),
                            contentDescription = stringResource(R.string.cd_save_language),
                            tint = BackgroundSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            viewModel.availableLanguages.forEach { language ->
                LanguageOptionItem(
                    language = language,
                    isSelected = selectedLanguage == language.code,
                    onClick = { selectedLanguage = language.code }
                )
            }
        }
    }
}

@Composable
private fun LanguageOptionItem(
    language: Language,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = if (isSelected) BackgroundSecondary else DarkSurface,
        contentColor = if (isSelected) Color.Black else ContentDefault,
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(46.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(language.flagRes),
                contentDescription = language.nativeName,
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = language.nativeName,
                style = AppTypography.bodyMedium.copy(
                    color = if (isSelected) Color.Black else ContentDefault,
                    fontWeight = FontWeight.Normal
                )
            )
        }
    }
}
