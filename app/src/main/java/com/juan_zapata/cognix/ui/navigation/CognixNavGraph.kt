package com.juan_zapata.cognix.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.outlined.LibraryBooks
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.juan_zapata.cognix.data.model.StudyMode
import com.juan_zapata.cognix.ui.screens.ai.AiGeneratorScreen
import com.juan_zapata.cognix.ui.screens.card.CreateCardScreen
import com.juan_zapata.cognix.ui.screens.deck.CreateDeckScreen
import com.juan_zapata.cognix.ui.screens.deck.DeckDetailScreen
import com.juan_zapata.cognix.ui.screens.deck.DeckLibraryScreen
import com.juan_zapata.cognix.ui.screens.home.HomeScreen
import com.juan_zapata.cognix.ui.screens.profile.ProfileScreen
import com.juan_zapata.cognix.ui.screens.stats.StatsScreen
import com.juan_zapata.cognix.ui.screens.study.BrainDumpResultsScreen
import com.juan_zapata.cognix.ui.screens.study.BrainDumpScreen
import com.juan_zapata.cognix.ui.screens.study.FeynmanModeScreen
import com.juan_zapata.cognix.ui.screens.study.LeitnerDashboardScreen
import com.juan_zapata.cognix.ui.screens.study.SessionCompleteScreen
import com.juan_zapata.cognix.ui.screens.study.SpeedQuizScreen
import com.juan_zapata.cognix.ui.screens.study.StudyModeSelectorScreen
import com.juan_zapata.cognix.ui.screens.study.StudySessionScreen

/**
 * Bottom navigation items
 */
sealed class BottomNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    object Home : BottomNavItem(
        route = Screen.Home.route,
        label = "Today",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home
    )
    object Library : BottomNavItem(
        route = Screen.Decks.route,
        label = "Library",
        selectedIcon = Icons.AutoMirrored.Filled.LibraryBooks,
        unselectedIcon = Icons.AutoMirrored.Outlined.LibraryBooks
    )
    object Stats : BottomNavItem(
        route = "stats",
        label = "Stats",
        selectedIcon = Icons.Filled.BarChart,
        unselectedIcon = Icons.Outlined.BarChart
    )
    object Profile : BottomNavItem(
        route = "profile",
        label = "Profile",
        selectedIcon = Icons.Filled.Person,
        unselectedIcon = Icons.Outlined.Person
    )
}

private val bottomNavItems = listOf(
    BottomNavItem.Home,
    BottomNavItem.Library,
    BottomNavItem.Stats,
    BottomNavItem.Profile
)

// Routes that should show the bottom bar
private val mainRoutes = setOf(
    Screen.Home.route,
    Screen.Decks.route,
    "stats",
    "profile"
)

@Composable
fun CognixNavGraph(
    navController: NavHostController = rememberNavController()
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Show bottom bar only on main routes
    val showBottomBar = currentRoute in mainRoutes

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    bottomNavItems.forEach { item ->
                        val selected = navBackStackEntry?.destination?.hierarchy?.any { 
                            it.route == item.route 
                        } == true
                        
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.label
                                )
                            },
                            label = { Text(item.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    onStartReview = { 
                        navController.navigate(Screen.Decks.route)
                    },
                    onNavigateDecks = { navController.navigate(Screen.Decks.route) }
                )
            }

            composable(Screen.Decks.route) {
                DeckLibraryScreen(
                    onNavigateToDetail = { deckId -> navController.navigate(Screen.DeckDetail.createRoute(deckId)) },
                    onNavigateToCreate = { type -> 
                        if (type == "AI") navController.navigate(Screen.AiGenerator.route)
                        else navController.navigate(Screen.CreateDeck.route)
                    }
                )
            }

            composable(Screen.CreateDeck.route) {
                CreateDeckScreen(
                    onBack = { navController.popBackStack() },
                    onNavigateToAI = { navController.navigate(Screen.AiGenerator.route) }
                )
            }

            composable(Screen.DeckDetail.route) { backStackEntry ->
                val deckId = backStackEntry.arguments?.getString("deckId") ?: return@composable
                DeckDetailScreen(
                    deckId = deckId,
                    onNavigateToCreateCard = { navController.navigate(Screen.CreateCard.createRoute(deckId)) },
                    onNavigateToStudy = {
                        // Now routes to mode selector instead of directly to study
                        navController.navigate(Screen.StudyModeSelector.createRoute(deckId))
                    }
                )
            }

            composable(Screen.CreateCard.route) { backStackEntry ->
                val deckId = backStackEntry.arguments?.getString("deckId") ?: return@composable
                CreateCardScreen(
                    deckId = deckId,
                    onBack = { navController.popBackStack() }
                )
            }

            // ── Study Mode Selector ──
            composable(Screen.StudyModeSelector.route) { backStackEntry ->
                val deckId = backStackEntry.arguments?.getString("deckId") ?: return@composable
                StudyModeSelectorScreen(
                    deckId = deckId,
                    onBack = { navController.popBackStack() },
                    onSelectMode = { mode ->
                        when (mode) {
                            StudyMode.FSRS_REVIEW -> navController.navigate(Screen.StudySession.createRoute(deckId))
                            StudyMode.SPEED_QUIZ -> navController.navigate(Screen.SpeedQuiz.createRoute(deckId))
                            StudyMode.FEYNMAN -> navController.navigate(Screen.FeynmanMode.createRoute(deckId))
                            StudyMode.INTERLEAVE -> navController.navigate(Screen.StudySession.createRoute(deckId)) // Reuses FSRS with shuffle
                            StudyMode.LEITNER -> navController.navigate(Screen.LeitnerDashboard.createRoute(deckId))
                            StudyMode.BRAIN_DUMP -> navController.navigate(Screen.BrainDump.createRoute(deckId))
                        }
                    }
                )
            }
            
            // ── Classic FSRS Study ──
            composable(Screen.StudySession.route) { backStackEntry ->
                val deckId = backStackEntry.arguments?.getString("deckId") ?: return@composable
                StudySessionScreen(
                    deckId = deckId,
                    onClose = { navController.popBackStack() },
                    onSessionComplete = { cards, retention, streak ->
                        navController.navigate(Screen.SessionComplete.createRoute(cards, retention, streak)) {
                            popUpTo(Screen.StudySession.route) { inclusive = true }
                        }
                    }
                )
            }

            // ── Speed Quiz ──
            composable(Screen.SpeedQuiz.route) { backStackEntry ->
                val deckId = backStackEntry.arguments?.getString("deckId") ?: return@composable
                SpeedQuizScreen(
                    deckId = deckId,
                    onClose = { navController.popBackStack() },
                    onComplete = { score, total ->
                        navController.navigate(Screen.SessionComplete.createRoute(total, score, 0)) {
                            popUpTo(Screen.SpeedQuiz.route) { inclusive = true }
                        }
                    }
                )
            }

            // ── Feynman Mode ──
            composable(Screen.FeynmanMode.route) { backStackEntry ->
                val deckId = backStackEntry.arguments?.getString("deckId") ?: return@composable
                FeynmanModeScreen(
                    deckId = deckId,
                    onClose = { navController.popBackStack() }
                )
            }

            // ── Leitner Dashboard ──
            composable(Screen.LeitnerDashboard.route) { backStackEntry ->
                val deckId = backStackEntry.arguments?.getString("deckId") ?: return@composable
                LeitnerDashboardScreen(
                    deckId = deckId,
                    onClose = { navController.popBackStack() },
                    onStartReview = {
                        navController.navigate(Screen.StudySession.createRoute(deckId))
                    }
                )
            }

            // ── Brain Dump ──
            composable(Screen.BrainDump.route) { backStackEntry ->
                val deckId = backStackEntry.arguments?.getString("deckId") ?: return@composable
                BrainDumpScreen(
                    deckId = deckId,
                    onClose = { navController.popBackStack() },
                    onShowResults = { recalled, total ->
                        navController.navigate(Screen.BrainDumpResults.createRoute(deckId, recalled, total)) {
                            popUpTo(Screen.BrainDump.route) { inclusive = true }
                        }
                    }
                )
            }

            // ── Brain Dump Results ──
            composable(Screen.BrainDumpResults.route) { backStackEntry ->
                val deckId = backStackEntry.arguments?.getString("deckId") ?: ""
                val recalled = backStackEntry.arguments?.getString("recalled")?.toIntOrNull() ?: 0
                val total = backStackEntry.arguments?.getString("total")?.toIntOrNull() ?: 0
                BrainDumpResultsScreen(
                    recalled = recalled,
                    total = total,
                    onStudyWeakCards = {
                        navController.navigate(Screen.StudySession.createRoute(deckId)) {
                            popUpTo(Screen.BrainDumpResults.route) { inclusive = true }
                        }
                    },
                    onBackToHome = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Home.route) { inclusive = true }
                        }
                    }
                )
            }
            
            composable(Screen.SessionComplete.route) { backStackEntry ->
                val cards = backStackEntry.arguments?.getString("cards")?.toIntOrNull() ?: 0
                val retention = backStackEntry.arguments?.getString("retention")?.toIntOrNull() ?: 85
                val streak = backStackEntry.arguments?.getString("streak")?.toIntOrNull() ?: 1
                
                SessionCompleteScreen(
                    cardsReviewed = cards,
                    retention = retention,
                    streak = streak,
                    onContinue = { navController.popBackStack() },
                    onBackToHome = { 
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Home.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.AiGenerator.route) {
                AiGeneratorScreen(
                    onImportComplete = { 
                        navController.navigate(Screen.Decks.route)
                    }
                )
            }
            
            // Stats and Profile screens
            composable("stats") {
                StatsScreen()
            }
            
            composable("profile") {
                ProfileScreen()
            }
        }
    }
}
