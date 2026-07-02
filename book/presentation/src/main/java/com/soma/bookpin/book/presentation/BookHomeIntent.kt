package com.soma.bookpin.book.presentation

import com.soma.bookpin.book.entity.BookSort
import com.soma.bookpin.common.presentation.mvi.MviIntent

sealed interface BookHomeIntent : MviIntent {
    data class QueryChanged(val query: String) : BookHomeIntent
    data class Search(val query: String) : BookHomeIntent
    data class SearchRecommended(val query: String) : BookHomeIntent
    data object ClearSearch : BookHomeIntent
    data object LoadNextPage : BookHomeIntent
    data class ToggleSort(val sort: BookSort) : BookHomeIntent
    data class ToggleBookmark(val id: String) : BookHomeIntent
    data class OpenDetail(val id: String) : BookHomeIntent
    data object OpenBookmarks : BookHomeIntent
}
