package com.soma.bookpin.book.presentation

import com.soma.bookpin.book.entity.BookSearchResultVO
import com.soma.bookpin.book.entity.BookSort
import com.soma.bookpin.book.entity.BookVO
import com.soma.bookpin.common.presentation.mvi.ReducerEvent

sealed interface BookHomeReducerEvent : ReducerEvent {
    data class QueryChanged(val query: String) : BookHomeReducerEvent
    data class SearchStarted(
        val query: String,
        val sort: BookSort,
        val recentQueries: List<String>,
    ) : BookHomeReducerEvent

    data class SearchResultLoaded(val result: BookSearchResultVO) : BookHomeReducerEvent
    data object SearchFailed : BookHomeReducerEvent
    data object LoadMoreStarted : BookHomeReducerEvent
    data class MorePageLoaded(val result: BookSearchResultVO, val page: Int) : BookHomeReducerEvent
    data object LoadMoreFailed : BookHomeReducerEvent
    data class SortChanged(val sort: BookSort) : BookHomeReducerEvent
    data class BookmarksChanged(val books: List<BookVO>) : BookHomeReducerEvent
    data object Cleared : BookHomeReducerEvent
}
