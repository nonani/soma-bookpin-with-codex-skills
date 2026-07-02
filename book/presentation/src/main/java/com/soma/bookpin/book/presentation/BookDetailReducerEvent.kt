package com.soma.bookpin.book.presentation

import com.soma.bookpin.book.entity.BookVO
import com.soma.bookpin.common.presentation.mvi.ReducerEvent

sealed interface BookDetailReducerEvent : ReducerEvent {
    data class BookLoaded(val book: BookVO) : BookDetailReducerEvent
    data class BookmarksChanged(val ids: Set<String>) : BookDetailReducerEvent
}
