package com.oglcnkrty.newsapp.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.oglcnkrty.core.common.R as CommonR
import com.oglcnkrty.core.common.ui.LoadingView
import com.oglcnkrty.feature.auth.login.LoginScreen
import com.oglcnkrty.feature.home.detail.ArticleDetailScreen
import com.oglcnkrty.feature.home.feed.HomeScreen
import com.oglcnkrty.feature.profile.ProfileScreen
import com.oglcnkrty.newsapp.R
import kotlinx.serialization.Serializable
import org.koin.androidx.compose.koinViewModel

@Serializable
private data object HomeRoute

@Serializable
private data object ProfileRoute

@Serializable
private data class ArticleRoute(val url: String)

private enum class Tab(val route: Any, @param:StringRes val label: Int, @param:DrawableRes val icon: Int) {
    HOME(HomeRoute, R.string.tab_news, CommonR.drawable.ic_news),
    PROFILE(ProfileRoute, R.string.tab_profile, R.drawable.ic_person)
}

@Composable
fun NewsAppRoot(viewModel: MainViewModel = koinViewModel()) {
    val sessionState by viewModel.sessionState.collectAsStateWithLifecycle()
    Surface(modifier = Modifier.fillMaxSize()) {
        when (sessionState) {
            SessionState.LOADING -> LoadingView()
            SessionState.SIGNED_OUT -> LoginScreen()
            SessionState.SIGNED_IN -> SignedInContent()
        }
    }
}

@Composable
private fun SignedInContent() {
    val navController = rememberNavController()
    val destination = navController.currentBackStackEntryAsState().value?.destination
    val currentTab = Tab.entries.find { destination?.hasRoute(it.route::class) == true }
    val onTabClick: (Tab) -> Unit = { tab ->
        navController.navigate(tab.route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints {
        // Landscape phones and tablets have width to spare but little height.
        val useRail = maxWidth >= 600.dp
        Scaffold(
            // Every screen draws its own top bar and handles the insets behind it.
            contentWindowInsets = WindowInsets(0),
            bottomBar = { if (currentTab != null && !useRail) BottomTabs(currentTab, onTabClick) }
        ) { padding ->
            Row(
                modifier = Modifier
                    .padding(padding)
                    .consumeWindowInsets(padding)
            ) {
                if (currentTab != null && useRail) SideTabs(currentTab, onTabClick)
                AppNavHost(navController, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun AppNavHost(navController: NavHostController, modifier: Modifier) {
    NavHost(navController = navController, startDestination = HomeRoute, modifier = modifier) {
        composable<HomeRoute> {
            HomeScreen(onArticleClick = { navController.navigate(ArticleRoute(it.url)) })
        }
        composable<ProfileRoute> { ProfileScreen() }
        composable<ArticleRoute> { entry ->
            ArticleDetailScreen(
                articleUrl = entry.toRoute<ArticleRoute>().url,
                onBack = { navController.navigateUp() }
            )
        }
    }
}

@Composable
private fun BottomTabs(currentTab: Tab, onTabClick: (Tab) -> Unit) {
    NavigationBar {
        Tab.entries.forEach { tab ->
            NavigationBarItem(
                selected = tab == currentTab,
                onClick = { onTabClick(tab) },
                icon = { Icon(painterResource(tab.icon), contentDescription = null) },
                label = { Text(stringResource(tab.label)) }
            )
        }
    }
}

@Composable
private fun SideTabs(currentTab: Tab, onTabClick: (Tab) -> Unit) {
    NavigationRail(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
        Spacer(Modifier.weight(1f))
        Tab.entries.forEach { tab ->
            NavigationRailItem(
                selected = tab == currentTab,
                onClick = { onTabClick(tab) },
                icon = { Icon(painterResource(tab.icon), contentDescription = null) },
                label = { Text(stringResource(tab.label)) }
            )
        }
        Spacer(Modifier.weight(1f))
    }
}
