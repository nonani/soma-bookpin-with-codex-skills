package com.soma.bookpin.main.presentation.deeplink

import android.net.Uri
import android.util.Log
import androidx.navigation3.runtime.NavKey
import com.soma.bookpin.book.domain.BookHomePage
import com.soma.bookpin.common.domain.navigation.NavRoute
import com.soma.bookpin.main.domain.deeplink.matchRoute
import com.soma.bookpin.main.presentation.navigation.GenericNavKey
import com.soma.bookpin.main.presentation.navigation.appRouteByPath
import com.soma.bookpin.main.presentation.navigation.appRoutePatterns

private const val TAG = "[DeepLink]"

fun Uri.resolveRoute(): NavRoute? {
    val segments = pathSegments?.filter { it.isNotEmpty() }?.takeIf { it.isNotEmpty() }
        ?: return null
    val query = queryParameterNames
        .filter { it.isNotEmpty() }
        .associateWith { (getQueryParameter(it) ?: "") }
    return matchRoute(
        segments = segments,
        query = query,
        literalPaths = appRouteByPath.keys,
        templates = appRoutePatterns.map { it.first },
    )
}

fun resolveStartStack(uri: Uri?): List<NavKey> {
    val route = uri?.resolveRoute()
    if (route == null) {
        if (uri != null) Log.w(TAG, "No matching route for uri=$uri")
        return listOf(GenericNavKey(BookHomePage.PATH))
    }
    val appRoute = appRouteByPath[route.path]
        ?: return listOf(GenericNavKey(BookHomePage.PATH))
    return appRoute.syntheticStack(route.args)
}

fun resolveNewIntentRoute(uri: Uri): NavRoute? {
    val route = uri.resolveRoute()
    if (route == null) {
        Log.w(TAG, "onNewIntent: unhandled uri=$uri")
        return null
    }
    return route
}
