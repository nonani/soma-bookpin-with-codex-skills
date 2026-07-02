package com.soma.bookpin.book.presentation

import com.soma.bookpin.book.entity.BookVO
import com.soma.bookpin.common.presentation.mvi.ReducerEvent

sealed interface BookBookmarksReducerEvent : ReducerEvent {
    data object LoadingStarted : BookBookmarksReducerEvent
    data class BookmarksLoaded(val books: List<BookVO>) : BookBookmarksReducerEvent
}
