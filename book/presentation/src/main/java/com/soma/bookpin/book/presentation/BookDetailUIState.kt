package com.soma.bookpin.book.presentation

import com.soma.bookpin.book.entity.BookVO
import com.soma.bookpin.common.presentation.mvi.UiState
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.collections.immutable.toImmutableSet

data class BookDetailUIState(
    val book: BookVO,
    val bookmarkedIds: ImmutableSet<String>,
    val isBookmarked: Boolean,
) : UiState {
    companion object {
        val empty = BookDetailUIState(
            book = BookVO.empty,
            bookmarkedIds = persistentSetOf(),
            isBookmarked = false,
        )

        fun BookDetailUIState.withBookmarks(ids: Set<String>): BookDetailUIState =
            copy(
                bookmarkedIds = ids.toImmutableSet(),
                isBookmarked = book.id in ids,
            )
    }
}
