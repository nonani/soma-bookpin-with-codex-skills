package com.soma.bookpin.book.presentation

import com.soma.bookpin.common.presentation.mvi.MviIntent

sealed interface BookBookmarksIntent : MviIntent {
    data class DeleteBookmark(val id: String) : BookBookmarksIntent
    data class OpenDetail(val id: String) : BookBookmarksIntent
    data object OpenExplore : BookBookmarksIntent
}
