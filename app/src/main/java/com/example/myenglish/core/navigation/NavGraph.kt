package com.example.myenglish.core.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.myenglish.feature.aiextract.AiExtractScreen
import com.example.myenglish.feature.home.HomeScreen
import com.example.myenglish.feature.profile.ProfileScreen
import com.example.myenglish.feature.wordadd.WordAddScreen

/**
 * Bottom navigation item data
 */
data class BottomNavItem(
    val route: NavRoute,
    val icon: ImageVector
)

/**
 * Main navigation graph with bottom navigation
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyEnglishNavGraph(
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val items = listOf(
        BottomNavItem(NavRoute.Home, Icons.Default.Face),
        BottomNavItem(NavRoute.WordAdd, Icons.Default.Add),
        BottomNavItem(NavRoute.AiExtract, Icons.Default.Star),
        BottomNavItem(NavRoute.Profile, Icons.Default.Person)
    )

    Scaffold(
        modifier = modifier,
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                items.forEach { item ->
                    NavigationBarItem(
                        icon = { Icon(item.icon, contentDescription = item.route.title) },
                        label = { Text(item.route.title) },
                        selected = currentDestination?.hierarchy?.any {
                            it.route == item.route.route
                        } == true,
                        onClick = {
                            navController.navigate(item.route.route) {
                                // Pop up to the start destination of the graph to
                                // avoid building up a large stack of destinations
                                // on the back stack as users select items
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                // Avoid multiple copies of the same destination when
                                // reselecting the same item
                                launchSingleTop = true
                                // Restore state when reselecting a previously selected item
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = NavRoute.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(NavRoute.Home.route) {
                HomeScreen()
            }
            composable(NavRoute.WordAdd.route) {
                WordAddScreen()
            }
            composable(NavRoute.AiExtract.route) {
                AiExtractScreen()
            }
            composable(NavRoute.Profile.route) {
                ProfileScreen()
            }
        }
    }
}
