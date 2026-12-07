package com.skysoftsolutions.localaiapp

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.skysoftsolutions.localaiapp.core.datastore.UserPreferences
import com.skysoftsolutions.localaiapp.core.datastore.UserPreferencesDataStore
import com.skysoftsolutions.localaiapp.core.designsystem.DevotionalPalette
import com.skysoftsolutions.localaiapp.core.designsystem.RadheRadheTheme
import com.skysoftsolutions.localaiapp.core.designsystem.RadheTheme
import com.skysoftsolutions.localaiapp.core.designsystem.component.DevotionalBottomNavigation
import com.skysoftsolutions.localaiapp.core.designsystem.component.DevotionalNavItem
import com.skysoftsolutions.localaiapp.core.designsystem.component.DevotionalScaffold
import com.skysoftsolutions.localaiapp.core.navigation.NavRoutes
import com.skysoftsolutions.localaiapp.core.notification.ReminderNotificationHelper
import com.skysoftsolutions.localaiapp.feature.bhajan.presentation.DevotionalMediaRoute
import com.skysoftsolutions.localaiapp.feature.bhajan.presentation.MediaCategory
import com.skysoftsolutions.localaiapp.feature.bhajan.presentation.RadhaNaamRoute
import com.skysoftsolutions.localaiapp.feature.history.presentation.ProgressRoute
import com.skysoftsolutions.localaiapp.feature.history.presentation.ProgressTab
import com.skysoftsolutions.localaiapp.feature.home.presentation.HomeRoute
import com.skysoftsolutions.localaiapp.feature.jaap.presentation.JaapRoute
import com.skysoftsolutions.localaiapp.feature.onboarding.presentation.OnboardingRoute
import com.skysoftsolutions.localaiapp.feature.reminder.presentation.ReminderRoute
import com.skysoftsolutions.localaiapp.feature.sankalp.presentation.SankalpRoute
import com.skysoftsolutions.localaiapp.feature.settings.presentation.SettingsRoute
import com.skysoftsolutions.localaiapp.feature.splash.presentation.SplashRoute
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    @Inject
    lateinit var preferencesDataStore: UserPreferencesDataStore

    private val pendingOpenJaap = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        pendingOpenJaap.value = intent?.getBooleanExtra(
            ReminderNotificationHelper.EXTRA_START_JAAP,
            false
        ) == true

        setContent {
            val prefs by preferencesDataStore.preferencesFlow.collectAsStateWithLifecycle(
                initialValue = UserPreferences()
            )
            RadheRadheTheme(themeMode = prefs.themeMode) {
                RadheRadheNavApp(
                    openJaapRequested = pendingOpenJaap.value,
                    onConsumeOpenJaap = { pendingOpenJaap.value = false }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.getBooleanExtra(ReminderNotificationHelper.EXTRA_START_JAAP, false)) {
            pendingOpenJaap.value = true
        }
    }
}

@Composable
fun RadheRadheNavApp(
    openJaapRequested: Boolean = false,
    onConsumeOpenJaap: () -> Unit = {}
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: NavRoutes.SPLASH
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val colors = RadheTheme.colors

    val showBottomBar = currentRoute in NavRoutes.bottomNavRoutes

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(NavRoutes.HOME) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    LaunchedEffect(openJaapRequested, currentRoute) {
        if (openJaapRequested && currentRoute != NavRoutes.SPLASH && currentRoute != NavRoutes.ONBOARDING) {
            onConsumeOpenJaap()
            navigateTopLevel(NavRoutes.JAAP)
        }
    }

    val navItems = listOf(
        DevotionalNavItem(
            route = NavRoutes.HOME,
            label = stringResource(id = R.string.nav_home),
            iconPainter = painterResource(id = R.drawable.ic_home)
        ),
        DevotionalNavItem(
            route = NavRoutes.JAAP,
            label = stringResource(id = R.string.nav_jaap),
            iconPainter = painterResource(id = R.drawable.ic_mala)
        ),
        DevotionalNavItem(
            route = NavRoutes.SANKALP,
            label = stringResource(id = R.string.nav_sankalp),
            iconPainter = painterResource(id = R.drawable.ic_sankalp)
        ),
        DevotionalNavItem(
            route = NavRoutes.PROGRESS,
            label = stringResource(id = R.string.nav_progress),
            iconPainter = painterResource(id = R.drawable.ic_history)
        ),
        DevotionalNavItem(
            route = NavRoutes.MY_SADHANA,
            label = stringResource(id = R.string.nav_my_sadhana),
            iconVector = Icons.Rounded.Spa
        )
    )

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = showBottomBar,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = colors.cardSurface,
                drawerShape = RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.heroGradient)
                        .statusBarsPadding()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.lotus),
                        contentDescription = null,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(id = R.string.app_title_hindi),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            color = DevotionalPalette.DivineGoldLight,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = stringResource(id = R.string.app_subtitle_hindi),
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = DevotionalPalette.SoftCream
                        )
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                val drawerDestinations = listOf(
                    Triple(NavRoutes.HOME, stringResource(id = R.string.nav_home), Icons.Rounded.AutoAwesome),
                    Triple(NavRoutes.JAAP, stringResource(id = R.string.shortcut_jap_mala), Icons.Rounded.AutoAwesome),
                    Triple(NavRoutes.SANKALP, stringResource(id = R.string.shortcut_sankalp), Icons.Rounded.AutoAwesome),
                    Triple(NavRoutes.HISTORY, stringResource(id = R.string.shortcut_history), Icons.Rounded.History),
                    Triple(NavRoutes.RADHA_NAAM, stringResource(id = R.string.shortcut_radha_naam), Icons.Rounded.AutoAwesome),
                    Triple(NavRoutes.REMINDERS, stringResource(id = R.string.shortcut_reminder), Icons.Rounded.Notifications),
                    Triple(NavRoutes.BHAJAN, stringResource(id = R.string.shortcut_bhajan), Icons.Rounded.LibraryMusic),
                    Triple(NavRoutes.PRAVACHAN, stringResource(id = R.string.shortcut_pravachan), Icons.Rounded.LibraryMusic),
                    Triple(NavRoutes.MY_SADHANA, stringResource(id = R.string.shortcut_settings), Icons.Rounded.Settings)
                )

                drawerDestinations.forEach { (route, label, icon) ->
                    NavigationDrawerItem(
                        label = { Text(label) },
                        selected = currentRoute == route,
                        onClick = {
                            scope.launch { drawerState.close() }
                            if (route in NavRoutes.bottomNavRoutes) {
                                navigateTopLevel(route)
                            } else {
                                navController.navigate(route) {
                                    launchSingleTop = true
                                }
                            }
                        },
                        icon = { Icon(imageVector = icon, contentDescription = null) },
                        colors = NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = colors.accentRose.copy(alpha = 0.14f),
                            selectedIconColor = colors.accentRose,
                            selectedTextColor = colors.accentRose,
                            unselectedIconColor = colors.textSecondary,
                            unselectedTextColor = colors.textPrimary,
                            unselectedContainerColor = Color.Transparent
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.weight(1f))
                HorizontalDivider(color = colors.cardBorder.copy(alpha = 0.5f))
                Text(
                    text = stringResource(id = R.string.independent_disclaimer),
                    style = MaterialTheme.typography.labelSmall.copy(color = colors.textSecondary),
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    ) {
        DevotionalScaffold(
            showTempleSilhouette = currentRoute != NavRoutes.SPLASH,
            useHeroTopGradient = true,
            bottomBar = {
                if (showBottomBar) {
                    DevotionalBottomNavigation(
                        items = navItems,
                        selectedRoute = currentRoute,
                        onSelect = ::navigateTopLevel
                    )
                }
            }
        ) { contentPadding ->
            NavHost(
                navController = navController,
                startDestination = NavRoutes.SPLASH,
                modifier = Modifier.fillMaxSize()
            ) {
                composable(NavRoutes.SPLASH) {
                    SplashRoute(
                        onNavigateToOnboarding = {
                            navController.navigate(NavRoutes.ONBOARDING) {
                                popUpTo(NavRoutes.SPLASH) { inclusive = true }
                            }
                        },
                        onNavigateToHome = {
                            val target = if (openJaapRequested) NavRoutes.JAAP else NavRoutes.HOME
                            if (openJaapRequested) onConsumeOpenJaap()
                            navController.navigate(target) {
                                popUpTo(NavRoutes.SPLASH) { inclusive = true }
                            }
                        }
                    )
                }

                composable(NavRoutes.ONBOARDING) {
                    OnboardingRoute(
                        onFinished = {
                            navController.navigate(NavRoutes.HOME) {
                                popUpTo(NavRoutes.ONBOARDING) { inclusive = true }
                            }
                        }
                    )
                }

                composable(NavRoutes.HOME) {
                    HomeRoute(
                        contentPadding = contentPadding,
                        onOpenDrawer = { scope.launch { drawerState.open() } },
                        onNavigate = { target ->
                            if (target in NavRoutes.bottomNavRoutes) {
                                navigateTopLevel(target)
                            } else {
                                navController.navigate(target) {
                                    launchSingleTop = true
                                }
                            }
                        }
                    )
                }

                composable(NavRoutes.JAAP) {
                    JaapRoute(
                        contentPadding = contentPadding,
                        onBackClick = { navigateTopLevel(NavRoutes.HOME) }
                    )
                }

                composable(NavRoutes.SANKALP) {
                    SankalpRoute(
                        contentPadding = contentPadding,
                        onBackClick = { navigateTopLevel(NavRoutes.HOME) },
                        onOpenReminders = {
                            navController.navigate(NavRoutes.REMINDERS) { launchSingleTop = true }
                        }
                    )
                }

                composable(NavRoutes.PROGRESS) {
                    ProgressRoute(
                        initialTab = ProgressTab.ANALYTICS,
                        contentPadding = contentPadding,
                        onBackClick = { navigateTopLevel(NavRoutes.HOME) }
                    )
                }

                composable(NavRoutes.HISTORY) {
                    ProgressRoute(
                        initialTab = ProgressTab.HISTORY,
                        contentPadding = contentPadding,
                        onBackClick = { navController.popBackStack() }
                    )
                }

                composable(NavRoutes.MY_SADHANA) {
                    SettingsRoute(
                        contentPadding = contentPadding,
                        onOpenDrawer = { scope.launch { drawerState.open() } },
                        onOpenReminders = {
                            navController.navigate(NavRoutes.REMINDERS) { launchSingleTop = true }
                        },
                        onOpenBhajans = {
                            navController.navigate(NavRoutes.BHAJAN) { launchSingleTop = true }
                        },
                        onOpenPravachan = {
                            navController.navigate(NavRoutes.PRAVACHAN) { launchSingleTop = true }
                        },
                        onOpenRadhaNaam = {
                            navController.navigate(NavRoutes.RADHA_NAAM) { launchSingleTop = true }
                        }
                    )
                }

                composable(NavRoutes.REMINDERS) {
                    ReminderRoute(
                        contentPadding = contentPadding,
                        onBackClick = { navController.popBackStack() }
                    )
                }

                composable(NavRoutes.RADHA_NAAM) {
                    RadhaNaamRoute(
                        contentPadding = contentPadding,
                        onBackClick = { navController.popBackStack() },
                        onStartJaapClick = { navigateTopLevel(NavRoutes.JAAP) },
                        onOpenAudioClick = {
                            navController.navigate(NavRoutes.BHAJAN) { launchSingleTop = true }
                        }
                    )
                }

                composable(NavRoutes.BHAJAN) {
                    DevotionalMediaRoute(
                        initialCategory = MediaCategory.BHAJAN,
                        contentPadding = contentPadding,
                        onBackClick = { navController.popBackStack() }
                    )
                }

                composable(NavRoutes.PRAVACHAN) {
                    DevotionalMediaRoute(
                        initialCategory = MediaCategory.PRAVACHAN,
                        contentPadding = contentPadding,
                        onBackClick = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
