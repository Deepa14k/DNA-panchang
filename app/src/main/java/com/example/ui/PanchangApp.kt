package com.example.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.domain.model.AppLanguage
import com.example.domain.model.BilingualText
import com.example.ui.components.CityPickerSheet
import com.example.ui.components.PanchangDatePickerDialog
import com.example.ui.components.SettingsSheet
import com.example.ui.screens.*
import com.example.ui.theme.PanchangTheme

enum class PanchangTab(
    val route: String,
    val label: BilingualText,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    TODAY("today", BilingualText("Panchang", "पंचांग"), Icons.Filled.WbSunny, Icons.Outlined.WbSunny),
    CALENDAR("calendar", BilingualText("Calendar", "कैलेंडर"), Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth),
    FESTIVALS("festivals", BilingualText("Festivals", "त्यौहार"), Icons.Filled.Celebration, Icons.Outlined.Celebration),
    KUNDALI("kundali", BilingualText("Kundali", "कुण्डली"), Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome),
    COMPASS("compass", BilingualText("Compass", "दिशा"), Icons.Filled.Explore, Icons.Outlined.Explore)
}

const val ROUTE_MUHURAT = "muhurat"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PanchangApp(viewModel: PanchangViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val lang = uiState.language

    var showCitySheet by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val isMuhuratRoute = currentDestination?.route == ROUTE_MUHURAT

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    PanchangTheme(language = lang) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                topBar = {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background,
                            titleContentColor = MaterialTheme.colorScheme.onBackground
                        ),
                        navigationIcon = {
                            if (isMuhuratRoute) {
                                IconButton(
                                    onClick = { navController.popBackStack() },
                                    modifier = Modifier.testTag("muhurat_back_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back"
                                    )
                                }
                            }
                        },
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (!isMuhuratRoute) {
                                    Image(
                                        painter = painterResource(id = R.drawable.ic_launcher_art),
                                        contentDescription = "DNA Panchang emblem",
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                    )
                                }
                                Text(
                                    text = if (isMuhuratRoute) {
                                        if (lang == AppLanguage.HINDI) "चौघड़िया मुहूर्त" else "Choghadiya"
                                    } else {
                                        if (lang == AppLanguage.HINDI) "डीएनए पंचांग" else "DNA Panchang"
                                    },
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        },
                        actions = {
                            // City pill
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { showCitySheet = true }
                                    .testTag("topbar_city_pill")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Filled.LocationOn,
                                        contentDescription = "Select City",
                                        modifier = Modifier.size(14.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(Modifier.width(3.dp))
                                    Text(
                                        text = uiState.selectedCity.name.get(lang),
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Spacer(Modifier.width(5.dp))

                            // Quick EN / हिं language toggle
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { viewModel.toggleLanguage() }
                                    .testTag("topbar_lang_toggle")
                            ) {
                                Text(
                                    text = if (lang == AppLanguage.HINDI) "EN" else "हिं",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }

                            IconButton(
                                onClick = { showSettingsSheet = true },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("topbar_settings_button")
                            ) {
                                Icon(
                                    Icons.Outlined.Tune,
                                    contentDescription = "Panchang Settings"
                                )
                            }
                        }
                    )
                },
                bottomBar = {
                    if (!useRail && !isMuhuratRoute) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 3.dp
                        ) {
                            PanchangTab.entries.forEach { tab ->
                                val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateToTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label.get(lang)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label.get(lang),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    modifier = Modifier.testTag("nav_${tab.route}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            Spacer(Modifier.height(12.dp))
                            PanchangTab.entries.forEach { tab ->
                                val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateToTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label.get(lang)
                                        )
                                    },
                                    label = { Text(tab.label.get(lang)) },
                                    modifier = Modifier.testTag("rail_${tab.route}")
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(MaterialTheme.colorScheme.background),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = PanchangTab.TODAY.route,
                            enterTransition = {
                                androidx.compose.animation.fadeIn(
                                    animationSpec = androidx.compose.animation.core.tween(160)
                                )
                            },
                            exitTransition = {
                                androidx.compose.animation.fadeOut(
                                    animationSpec = androidx.compose.animation.core.tween(120)
                                )
                            },
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 720.dp)
                        ) {
                            composable(PanchangTab.TODAY.route) {
                                TodayScreen(
                                    uiState = uiState,
                                    onStepDay = viewModel::stepDay,
                                    onJumpToToday = viewModel::jumpToToday,
                                    onOpenDatePicker = { showDatePicker = true },
                                    onOpenChoghadiya = { navController.navigate(ROUTE_MUHURAT) }
                                )
                            }
                            composable(PanchangTab.CALENDAR.route) {
                                CalendarScreen(
                                    uiState = uiState,
                                    onStepMonth = viewModel::stepCalendarMonth,
                                    onSelectDate = viewModel::selectCalendarCellDate,
                                    onJumpToday = viewModel::jumpToToday,
                                    onOpenSelectedInToday = {
                                        viewModel.openCalendarSelectionInToday()
                                        navigateToTab(PanchangTab.TODAY.route)
                                    }
                                )
                            }
                            composable(PanchangTab.FESTIVALS.route) {
                                FestivalsScreen(
                                    uiState = uiState,
                                    onCategorySelected = viewModel::setFestivalCategory,
                                    onSearchQueryChange = viewModel::setFestivalSearchQuery,
                                    onStepYear = viewModel::stepFestivalsYear,
                                    onOpenFestivalDate = { date ->
                                        viewModel.selectDate(date)
                                        navigateToTab(PanchangTab.TODAY.route)
                                    }
                                )
                            }
                            composable(PanchangTab.KUNDALI.route) {
                                KundaliScreen(
                                    uiState = uiState,
                                    onSetMilanMode = viewModel::setKundaliMilanMode,
                                    onUpdateSelfBirth = viewModel::updateSelfBirth,
                                    onUpdateGroomBirth = viewModel::updateGroomBirth,
                                    onUpdateBrideBirth = viewModel::updateBrideBirth
                                )
                            }
                            composable(PanchangTab.COMPASS.route) {
                                CompassScreen(language = lang)
                            }
                            composable(ROUTE_MUHURAT) {
                                MuhuratScreen(
                                    uiState = uiState,
                                    onSelectDayMode = viewModel::setChoghadiyaDayMode
                                )
                            }
                        }
                    }
                }
            }

            if (showCitySheet) {
                CityPickerSheet(
                    selectedCity = uiState.selectedCity,
                    language = lang,
                    onSelectCity = viewModel::selectCity,
                    onDismiss = { showCitySheet = false }
                )
            }

            if (showSettingsSheet) {
                SettingsSheet(
                    language = lang,
                    tradition = uiState.tradition,
                    selectedCity = uiState.selectedCity,
                    onLanguageChange = viewModel::setLanguage,
                    onTraditionChange = viewModel::setTradition,
                    onOpenCityPicker = { showCitySheet = true },
                    onDismiss = { showSettingsSheet = false }
                )
            }

            if (showDatePicker) {
                PanchangDatePickerDialog(
                    initialDate = uiState.selectedDate,
                    onDateSelected = viewModel::selectDate,
                    onDismiss = { showDatePicker = false }
                )
            }
        }
    }
}
