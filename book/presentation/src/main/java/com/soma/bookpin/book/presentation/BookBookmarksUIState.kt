package com.soma.bookpin.book.presentation

import com.soma.bookpin.book.entity.BookVO
import com.soma.bookpin.common.presentation.mvi.UiState
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList

data class BookBookmarksUIState(
    val isLoading: Boolean,
    val books: ImmutableList<BookItemUiState>,
    val rawBooks: ImmutableList<BookVO>,
) : UiState {
    fun rawBookById(id: String): BookVO? = rawBooks.firstOrNull { it.id == id }

    companion object {
        val empty = BookBookmarksUIState(
            isLoading = true,
            books = persistentListOf(),
            rawBooks = persistentListOf(),
        )

        fun fromBooks(books: List<BookVO>): BookBookmarksUIState {
            val ids = books.mapTo(HashSet(books.size)) { it.id }
            return BookBookmarksUIState(
                isLoading = false,
                books = books.map { it.toItemUiState(ids) }.toImmutableList(),
                rawBooks = books.toImmutableList(),
            )
        }
    }
}
