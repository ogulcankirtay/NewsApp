package com.oglcnkrty.newsapp.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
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
    HOME(HomeRoute, R.string.tab_news, R.drawable.ic_news),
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SignedInContent() {
    val navController = rememberNavController()
    val destination = navController.currentBackStackEntryAsState().value?.destination
    val currentTab = Tab.entries.find { destination?.hasRoute(it.route::class) == true }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(currentTab?.label ?: R.string.app_name)) },
                navigationIcon = {
                    if (destination != null && currentTab == null) {
                        IconButton(onClick = { navController.navigateUp() }) {
                            Icon(
                                painter = painterResource(R.drawable.ic_arrow_back),
                                contentDescription = stringResource(R.string.action_back)
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            if (currentTab != null) {
                NavigationBar {
                    Tab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = tab == currentTab,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(painterResource(tab.icon), contentDescription = null) },
                            label = { Text(stringResource(tab.label)) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = HomeRoute,
            modifier = Modifier.padding(padding)
        ) {
            composable<HomeRoute> {
                HomeScreen(onArticleClick = { navController.navigate(ArticleRoute(it.url)) })
            }
            composable<ProfileRoute> { ProfileScreen() }
            composable<ArticleRoute> { entry ->
                ArticleDetailScreen(articleUrl = entry.toRoute<ArticleRoute>().url)
            }
        }
    }
}
