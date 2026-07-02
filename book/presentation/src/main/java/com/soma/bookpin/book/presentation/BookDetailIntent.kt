package com.soma.bookpin.book.presentation

import com.soma.bookpin.book.domain.BookDetailPage
import com.soma.bookpin.common.presentation.mvi.MviIntent

sealed interface BookDetailIntent : MviIntent {
    data class Load(val args: BookDetailPage.Args) : BookDetailIntent
    data object ToggleBookmark : BookDetailIntent
    data object Back : BookDetailIntent
}
