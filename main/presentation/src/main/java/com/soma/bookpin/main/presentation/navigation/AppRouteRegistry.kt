package com.soma.bookpin.main.presentation.navigation

import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.soma.bookpin.book.domain.BookBookmarksPage as BookBookmarksRoute
import com.soma.bookpin.book.domain.BookDetailPage as BookDetailRoute
import com.soma.bookpin.book.domain.BookHomePage as BookHomeRoute
import com.soma.bookpin.book.presentation.BookBookmarksPage as BookBookmarksScreen
import com.soma.bookpin.book.presentation.BookBookmarksViewModel
import com.soma.bookpin.book.presentation.BookDetailPage as BookDetailScreen
import com.soma.bookpin.book.presentation.BookDetailViewModel
import com.soma.bookpin.book.presentation.BookHomePage as BookHomeScreen
import com.soma.bookpin.book.presentation.BookHomeViewModel
import com.soma.bookpin.main.domain.deeplink.RoutePattern

val appRoutes: List<AppRoute> = listOf(
    AppRoute(
        path = BookHomeRoute.PATH,
        render = { BookHomeScreen(viewModel = hiltViewModel<BookHomeViewModel>()) },
    ),
    AppRoute(
        path = BookBookmarksRoute.PATH,
        syntheticStack = { args ->
            listOf(
                GenericNavKey(BookHomeRoute.PATH),
                GenericNavKey(BookBookmarksRoute.PATH, args),
            )
        },
        render = { BookBookmarksScreen(viewModel = hiltViewModel<BookBookmarksViewModel>()) },
    ),
    AppRoute(
        path = BookDetailRoute.PATH,
        syntheticStack = { args ->
            listOf(
                GenericNavKey(BookHomeRoute.PATH),
                GenericNavKey(BookDetailRoute.PATH, args),
            )
        },
        render = { rawArgs ->
            BookDetailScreen(
                args = BookDetailRoute.Args.from(rawArgs),
                viewModel = hiltViewModel<BookDetailViewModel>(),
            )
        },
    ),
)

val appRouteByPath: Map<String, AppRoute> = appRoutes.associateBy { it.path }

val bottomTabRoutes: List<AppRoute> = appRoutes.filter { it.isBottomTab }

val appRoutePatterns: List<Pair<RoutePattern, AppRoute>> = appRoutes
    .map { route -> RoutePattern(route.path) to route }
    .filter { (pattern, _) -> pattern.hasParams }
