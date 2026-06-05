package com.custom.ringtone.music.sounds.navigation

import android.util.Log
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import androidx.navigationevent.compose.rememberNavigationEventDispatcherOwner
import androidx.compose.ui.graphics.Color
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.custom.ringtone.music.sounds.navigation.Routes.SplashRoute
import com.custom.ringtone.music.sounds.navigation.Routes.OnboardingRoute
import com.custom.ringtone.music.sounds.navigation.Routes.MainRoute
import com.custom.ringtone.music.sounds.navigation.Routes.AudioInfoRoute
import com.custom.ringtone.music.sounds.navigation.Routes.AudioDownloadRoute
import com.custom.ringtone.music.sounds.data.remote.dto.TikTokData
import com.custom.ringtone.music.sounds.ui.audio_info.AudioErrorScreen
import com.custom.ringtone.music.sounds.ui.audio_info.AudioDownloadScreen
import com.custom.ringtone.music.sounds.ui.audio_info.AudioInfoScreen
import com.custom.ringtone.music.sounds.ui.ringtone_preview.RingtoneAudioPreviewScreen
import com.custom.ringtone.music.sounds.ui.category_list.CategoryListScreen
import com.custom.ringtone.music.sounds.ui.category_list.CategoryListScreenViewModel
import com.custom.ringtone.music.sounds.ui.download_audio_preview.DownloadAudioPreviewScreen
import com.custom.ringtone.music.sounds.ui.download_history.DownloadHistoryScreen
import com.custom.ringtone.music.sounds.ui.main.MainScreen
import com.google.gson.Gson
import com.custom.ringtone.music.sounds.ui.onboarding.OnboardingScreen
import com.custom.ringtone.music.sounds.ui.search.SearchScreen
import com.custom.ringtone.music.sounds.ui.language.LanguageScreen
import com.custom.ringtone.music.sounds.ui.settings.SettingsScreen
import com.custom.ringtone.music.sounds.ui.splash.SplashScreen

private const val NavTransitionDurationMs = 300

@Composable
fun AppNavigation() {
    val backStack = rememberNavBackStack(SplashRoute)
    val navigationEventDispatcherOwner = rememberNavigationEventDispatcherOwner(parent = null)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        CompositionLocalProvider(
            LocalNavigationEventDispatcherOwner provides navigationEventDispatcherOwner,
        ) {
        NavDisplay(
            modifier = Modifier.fillMaxSize(),
            backStack = backStack,
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator()
            ),
            onBack = { backStack.removeLastOrNull() },
            transitionSpec = {
                slideInHorizontally(
                    initialOffsetX = { fullWidth -> fullWidth },
                    animationSpec = tween(NavTransitionDurationMs),
                ) togetherWith slideOutHorizontally(
                    targetOffsetX = { fullWidth -> -fullWidth / 4 },
                    animationSpec = tween(NavTransitionDurationMs),
                )
            },
            popTransitionSpec = {
                slideInHorizontally(
                    initialOffsetX = { fullWidth -> -fullWidth / 4 },
                    animationSpec = tween(NavTransitionDurationMs),
                ) togetherWith slideOutHorizontally(
                    targetOffsetX = { fullWidth -> fullWidth },
                    animationSpec = tween(NavTransitionDurationMs),
                )
            },
            predictivePopTransitionSpec = { _ ->
                slideInHorizontally(
                    initialOffsetX = { fullWidth -> -fullWidth / 4 },
                    animationSpec = tween(NavTransitionDurationMs),
                ) togetherWith slideOutHorizontally(
                    targetOffsetX = { fullWidth -> fullWidth },
                    animationSpec = tween(NavTransitionDurationMs),
                )
            },
            entryProvider = entryProvider {
                entry<SplashRoute> {
                    SplashScreen(
                        onOnboarding = {
                            backStack.clear()
                            backStack.add(OnboardingRoute)
                        },
                        onMain = {
                            backStack.clear()
                            backStack.add(MainRoute)
                        },
                    )
                }
                entry<OnboardingRoute> {
                    OnboardingScreen(
                        onDone = {
                            backStack.clear()
                            backStack.add(MainRoute)
                        },
                    )
                }

                entry<MainRoute> {
                    MainScreen(
                        onOpenPlayer = { id ->
                            backStack.add(Routes.RingtoneAudioPreviewRoute(id)); Log.d(
                            "AppNavigation",
                            "RingtoneAudioPreviewRoute onOpenPlayer: $id"
                        )
                        },
                        onOpenDownload = { id ->
                            backStack.add(Routes.AudioPreviewRoute(id)); Log.d(
                            "AppNavigation",
                            "AudioPreviewRoute onOpenDownload: $id"
                        )
                        },
                        onOpenCategory = { id, name ->
                            backStack.add(
                                Routes.CategoryListRoute(
                                    id,
                                    name
                                )
                            ); Log.d("AppNavigation", "CategoryListRoute onOpenCategory: $id")
                        },
                        onOpenSearch = { backStack.add(Routes.SearchRoute) },
                        onOpenSetting = { backStack.add(Routes.SettingRoute) },
                        onOpenAudioInfo = { data ->
                            backStack.add(AudioInfoRoute(Gson().toJson(data)))
                        },
                        onOpenErrorInfo = { backStack.add(Routes.AudioErrorRoute) },
                        onOpenDownloadHistory = { backStack.add(Routes.DownloadHistoryRoute) }
                    )
                }

                entry<Routes.SearchRoute> {
                    SearchScreen(
                        onBack = { backStack.removeLastOrNull() },
                        onOpenPlayer = { backStack.add(Routes.RingtoneAudioPreviewRoute(it)) }
                    )
                }

                entry<Routes.SettingRoute> {
                    SettingsScreen(
                        onBack = { backStack.removeLastOrNull() },
                        onOpenLanguage = { backStack.add(Routes.LanguageRoute) }
                    )
                }

                entry<Routes.LanguageRoute> {
                    LanguageScreen(
                        onBack = { backStack.removeLastOrNull() }
                    )
                }

                entry<AudioInfoRoute> { route ->

                    val gson = remember { Gson() }
                    val data = remember(route.tikTokDataJson) {
                        gson.fromJson(route.tikTokDataJson, TikTokData::class.java)
                    }
                    AudioInfoScreen(
                        data = data,
                        onBack = { backStack.removeLastOrNull() },
                        onStartDownload = {
                            backStack.add(AudioDownloadRoute(Gson().toJson(it)))
                        },
                    )
                }
                entry<AudioDownloadRoute> { route ->
                    val gson = remember { Gson() }
                    val downloadData = remember(route.tikTokDataJson) {
                        gson.fromJson(route.tikTokDataJson, TikTokData::class.java)
                    }
                    val ringtoneId = downloadData.id
                    AudioDownloadScreen(
                        data = downloadData,
                        onContinue = {
                            ringtoneId?.let { id ->
                                while (backStack.lastOrNull() !is MainRoute) {
                                    backStack.removeLastOrNull()
                                }
                                backStack.add(
                                    Routes.RingtoneAudioPreviewRoute(id)
                                )
                            }
                        },
                        onBack = { backStack.removeLastOrNull() },
                    )
                }
                entry<Routes.AudioErrorRoute> {
                    AudioErrorScreen(
                        onBack = { backStack.removeLastOrNull() }
                    )
                }
                entry<Routes.AudioPreviewRoute> { route ->
                    DownloadAudioPreviewScreen(
                        ringtoneId = route.ringtoneId,
                        onBack = {
                            while (backStack.size > 1) {
                                backStack.removeLastOrNull()
                            }
                        }
                    )
                }
                entry<Routes.RingtoneAudioPreviewRoute> { route ->
                    RingtoneAudioPreviewScreen(
                        ringtoneId = route.ringtoneId,
                        onBack = {
                            backStack.removeLastOrNull()
                        },
                        onDeleted = {
                            backStack.removeLastOrNull()
                        }
                    )
                }
                entry<Routes.CategoryListRoute> { route ->
                    val viewModel =
                        hiltViewModel<CategoryListScreenViewModel, CategoryListScreenViewModel.Factory>(
                            creationCallback = { factory -> factory.create(route) }
                        )
                    CategoryListScreen(
                        viewModel = viewModel,
                        onBack = { backStack.removeLastOrNull() },
                        onOpenPlayer = { backStack.add(Routes.RingtoneAudioPreviewRoute(it)) },
                    )
                }
                entry<Routes.DownloadHistoryRoute> {
                    DownloadHistoryScreen(
                        onBack = { backStack.removeLastOrNull() },
                        onOpenPlayer = { backStack.add(Routes.RingtoneAudioPreviewRoute(it)) },
                    )
                }
            },
        )
        }
    }
}
