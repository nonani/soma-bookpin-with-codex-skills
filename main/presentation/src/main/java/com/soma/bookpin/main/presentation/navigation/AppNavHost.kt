package com.soma.bookpin.main.presentation.navigation

import android.util.Log
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.soma.bookpin.book.domain.BookHomePage
import com.soma.bookpin.common.domain.navigation.NavRoute
import com.soma.bookpin.common.domain.navigation.NavSignal
import com.soma.bookpin.common.presentation.helper.LocalNavigationHelper
import com.soma.bookpin.common.presentation.jank.JankPageEffect

@Composable
fun AppNavHost(
    backStack: NavBackStack<NavKey>,
    modifier: Modifier = Modifier,
) {
    val navigationHelper = LocalNavigationHelper.current

    LaunchedEffect(Unit) {
        navigationHelper.navigationFlow.collect { signal ->
            when (signal) {
                is NavSignal.GoToDestPage -> handleNavRoute(signal.route, backStack)
                is NavSignal.DeepLink -> handleDeepLink(signal.route, backStack)
                NavSignal.Back -> backStack.removeLastOrNull()
            }
        }
    }

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        modifier = modifier,
        transitionSpec = { EnterTransition.None togetherWith ExitTransition.None },
        popTransitionSpec = { EnterTransition.None togetherWith ExitTransition.None },
        predictivePopTransitionSpec = { EnterTransition.None togetherWith ExitTransition.None },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = entryProvider {
            entry<GenericNavKey> { navKey ->
                val route = appRouteByPath[navKey.path]
                if (route == null) {
                    Log.w(TAG, "Unknown path on render: ${navKey.path}")
                    LocalNavigationHelper.current.navigateTo(BookHomePage)
                    return@entry
                }
                JankPageEffect(navKey.path.ifEmpty { "bookHome" })
                route.render(navKey.args)
            }
        }
    )
}

private const val TAG = "[Navigation]"
private const val INDEX_NOT_FOUND = -1

fun handleNavRoute(route: NavRoute, backStack: NavBackStack<NavKey>) {
    if (appRouteByPath[route.path] == null) {
        Log.w(TAG, "Unhandled NavRoute: ${route.path}")
        return
    }
    val navKey = GenericNavKey.of(route)
    if (route.path == BookHomePage.PATH) {
        navigateToHomeStack(backStack)
    } else if (backStack.lastOrNull() != navKey) {
        if (backStack.contains(navKey)) {
            backStack.bringToFront(navKey)
        } else {
            backStack.add(navKey)
        }
        Log.d(TAG, "navigateTo: $navKey")
    }
}

fun handleDeepLink(route: NavRoute, backStack: NavBackStack<NavKey>) {
    val appRoute = appRouteByPath[route.path]
    if (appRoute == null) {
        Log.w(TAG, "Unhandled deep-link route: ${route.path}")
        return
    }
    if (appRoute.isBottomTab) {
        handleNavRoute(route, backStack)
        return
    }
    val target = GenericNavKey.of(route)
    if (backStack.lastOrNull() == target) return
    backStack.bringToFront(target)
    Log.d(TAG, "deepLink bringToFront: $target")
}

private fun NavBackStack<NavKey>.bringToFront(key: NavKey) {
    removeAll { it == key }
    add(key)
}

private fun navigateToHomeStack(backStack: NavBackStack<NavKey>) {
    val homeIndex = backStack.indexOfFirst { it is GenericNavKey && it.path == BookHomePage.PATH }
    if (homeIndex == INDEX_NOT_FOUND) {
        backStack.clear()
        backStack.add(GenericNavKey(BookHomePage.PATH))
        Log.d(TAG, "navigateTo: BookHome (fresh stack)")
    } else {
        while (backStack.size > homeIndex + 1) {
            backStack.removeAt(backStack.lastIndex)
        }
        Log.d(TAG, "BackNavigate To: BookHome")
    }
}
