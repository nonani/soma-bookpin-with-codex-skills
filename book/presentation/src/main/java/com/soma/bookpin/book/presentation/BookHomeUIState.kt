package com.soma.bookpin.book.presentation

import com.soma.bookpin.book.entity.BookSearchResultVO
import com.soma.bookpin.book.entity.BookSort
import com.soma.bookpin.book.entity.BookVO
import com.soma.bookpin.common.presentation.mvi.UiState
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toImmutableSet

data class BookHomeUIState(
    val query: String,
    val sort: BookSort,
    val isLoading: Boolean,
    val isLoadingMore: Boolean,
    val isLastPage: Boolean,
    val hasSearched: Boolean,
    val currentPage: Int,
    val recommendedQueries: ImmutableList<String>,
    val recentQueries: ImmutableList<String>,
    val searchResults: ImmutableList<BookItemUiState>,
    val bookmarkedPreview: ImmutableList<BookItemUiState>,
    val bookmarkedIds: ImmutableSet<String>,
    val rawSearchBooks: ImmutableList<BookVO>,
    val rawBookmarkedBooks: ImmutableList<BookVO>,
) : UiState {
    fun rawBookById(id: String): BookVO? =
        rawSearchBooks.firstOrNull { it.id == id } ?: rawBookmarkedBooks.firstOrNull { it.id == id }

    fun appendPage(result: BookSearchResultVO, page: Int): BookHomeUIState {
        val existingIds = rawSearchBooks.mapTo(HashSet(rawSearchBooks.size)) { it.id }
        val newItems = result.items.filterNot { it.id in existingIds }
        return copy(
            isLoadingMore = false,
            isLastPage = result.isEnd || result.items.isEmpty(),
            currentPage = page,
            searchResults = (searchResults + newItems.map { it.toItemUiState(bookmarkedIds) }).toImmutableList(),
            rawSearchBooks = (rawSearchBooks + newItems).toImmutableList(),
        )
    }

    fun withBookmarks(books: List<BookVO>): BookHomeUIState {
        val ids = books.mapTo(HashSet(books.size)) { it.id }.toImmutableSet()
        return copy(
            bookmarkedIds = ids,
            bookmarkedPreview = books.take(PREVIEW_BOOKMARK_COUNT).map { it.toItemUiState(ids) }.toImmutableList(),
            rawBookmarkedBooks = books.toImmutableList(),
            searchResults = rawSearchBooks.map { it.toItemUiState(ids) }.toImmutableList(),
        )
    }

    fun recentWith(query: String): List<String> =
        (listOf(query) + recentQueries.filterNot { it == query }).take(MAX_RECENT_QUERY_COUNT)

    companion object {
        const val FIRST_PAGE = 1
        private const val MAX_RECENT_QUERY_COUNT = 6
        private const val PREVIEW_BOOKMARK_COUNT = 8

        val empty = BookHomeUIState(
            query = "",
            sort = BookSort.ACCURACY,
            isLoading = false,
            isLoadingMore = false,
            isLastPage = false,
            hasSearched = false,
            currentPage = FIRST_PAGE,
            recommendedQueries = persistentListOf("코틀린", "안드로이드", "클린 아키텍처", "리팩터링"),
            recentQueries = persistentListOf(),
            searchResults = persistentListOf(),
            bookmarkedPreview = persistentListOf(),
            bookmarkedIds = persistentSetOf(),
            rawSearchBooks = persistentListOf(),
            rawBookmarkedBooks = persistentListOf(),
        )

        fun fromSearchResult(
            state: BookHomeUIState,
            query: String,
            result: BookSearchResultVO,
        ): BookHomeUIState = state.copy(
            query = query,
            isLoading = false,
            isLoadingMore = false,
            isLastPage = result.isEnd || result.items.isEmpty(),
            hasSearched = true,
            currentPage = FIRST_PAGE,
            searchResults = result.items.map { it.toItemUiState(state.bookmarkedIds) }.toImmutableList(),
            rawSearchBooks = result.items.toImmutableList(),
        )
    }
}
