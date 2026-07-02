package com.soma.bookpin.book.presentation

import androidx.lifecycle.viewModelScope
import com.soma.bookpin.book.domain.BookBookmarksPage
import com.soma.bookpin.book.domain.BookDetailPage
import com.soma.bookpin.book.domain.BookUseCase
import com.soma.bookpin.book.entity.BookSort
import com.soma.bookpin.common.domain.helper.MessageHelper
import com.soma.bookpin.common.domain.helper.NavigationHelper
import com.soma.bookpin.common.presentation.R
import com.soma.bookpin.common.presentation.mvi.MviViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BookHomeViewModel @Inject constructor(
    private val bookUseCase: BookUseCase,
    private val messageHelper: MessageHelper,
    private val navigationHelper: NavigationHelper,
) : MviViewModel<BookHomeIntent, BookHomeUIState, BookHomeReducerEvent>(BookHomeUIState.empty) {
    private var searchJob: Job? = null
    private var searchedQuery: String = ""

    init {
        observeBookmarks()
    }

    override fun onIntent(intent: BookHomeIntent) {
        when (intent) {
            is BookHomeIntent.QueryChanged -> dispatch(BookHomeReducerEvent.QueryChanged(intent.query))
            is BookHomeIntent.Search -> search(intent.query, currentState.sort)
            is BookHomeIntent.SearchRecommended -> search(intent.query, currentState.sort)
            BookHomeIntent.ClearSearch -> clear()
            BookHomeIntent.LoadNextPage -> loadNextPage()
            is BookHomeIntent.ToggleSort -> changeSort(intent.sort)
            is BookHomeIntent.ToggleBookmark -> toggleBookmark(intent.id)
            is BookHomeIntent.OpenDetail -> openDetail(intent.id)
            BookHomeIntent.OpenBookmarks -> navigationHelper.navigateTo(BookBookmarksPage)
        }
    }

    override fun reduce(state: BookHomeUIState, event: BookHomeReducerEvent): BookHomeUIState =
        when (event) {
            is BookHomeReducerEvent.QueryChanged -> state.copy(query = event.query)
            is BookHomeReducerEvent.SearchStarted -> state.copy(
                query = event.query,
                sort = event.sort,
                isLoading = true,
                hasSearched = true,
                isLastPage = false,
                currentPage = BookHomeUIState.FIRST_PAGE,
                recentQueries = event.recentQueries.toImmutableList(),
            )

            is BookHomeReducerEvent.SearchResultLoaded ->
                BookHomeUIState.fromSearchResult(state, state.query, event.result)

            BookHomeReducerEvent.SearchFailed -> state.copy(isLoading = false)
            BookHomeReducerEvent.LoadMoreStarted -> state.copy(isLoadingMore = true)
            is BookHomeReducerEvent.MorePageLoaded -> state.appendPage(event.result, event.page)
            BookHomeReducerEvent.LoadMoreFailed -> state.copy(isLoadingMore = false)
            is BookHomeReducerEvent.SortChanged -> state.copy(sort = event.sort)
            is BookHomeReducerEvent.BookmarksChanged -> state.withBookmarks(event.books)
            BookHomeReducerEvent.Cleared -> BookHomeUIState.empty.withBookmarks(state.rawBookmarkedBooks)
        }

    private fun observeBookmarks() {
        viewModelScope.launch {
            bookUseCase.getBookmarkedBooks()
                .distinctUntilChanged()
                .collect { books -> dispatch(BookHomeReducerEvent.BookmarksChanged(books)) }
        }
    }

    private fun search(query: String, sort: BookSort) {
        val trimmed = query.trim()
        dispatch(BookHomeReducerEvent.QueryChanged(query))
        if (trimmed.isEmpty()) return

        searchedQuery = trimmed
        searchJob?.cancel()
        dispatch(
            BookHomeReducerEvent.SearchStarted(
                query = trimmed,
                sort = sort,
                recentQueries = currentState.recentWith(trimmed),
            )
        )
        searchJob = viewModelScope.launch {
            runCatching {
                bookUseCase.searchBooks(
                    query = trimmed,
                    page = BookHomeUIState.FIRST_PAGE,
                    sort = sort,
                )
            }.onSuccess { result ->
                dispatch(BookHomeReducerEvent.SearchResultLoaded(result))
            }.onFailure {
                dispatch(BookHomeReducerEvent.SearchFailed)
                messageHelper.showSnackBar(messageRes = R.string.book_search_failed)
            }
        }
    }

    private fun clear() {
        searchJob?.cancel()
        searchedQuery = ""
        dispatch(BookHomeReducerEvent.Cleared)
    }

    private fun loadNextPage() {
        val state = currentState
        if (!state.hasSearched || state.isLoading || state.isLoadingMore || state.isLastPage) return
        if (searchedQuery.isEmpty()) return

        val nextPage = state.currentPage + 1
        dispatch(BookHomeReducerEvent.LoadMoreStarted)
        searchJob = viewModelScope.launch {
            runCatching {
                bookUseCase.searchBooks(
                    query = searchedQuery,
                    page = nextPage,
                    sort = state.sort,
                )
            }.onSuccess { result ->
                dispatch(BookHomeReducerEvent.MorePageLoaded(result, nextPage))
            }.onFailure {
                dispatch(BookHomeReducerEvent.LoadMoreFailed)
                messageHelper.showSnackBar(messageRes = R.string.book_search_failed)
            }
        }
    }

    private fun changeSort(sort: BookSort) {
        dispatch(BookHomeReducerEvent.SortChanged(sort))
        if (currentState.hasSearched && searchedQuery.isNotEmpty()) {
            search(searchedQuery, sort)
        }
    }

    private fun toggleBookmark(id: String) {
        val book = currentState.rawBookById(id) ?: return
        viewModelScope.launch {
            if (id in currentState.bookmarkedIds) {
                bookUseCase.removeBookmark(id)
            } else {
                bookUseCase.addBookmark(book)
            }
        }
    }

    private fun openDetail(id: String) {
        val book = currentState.rawBookById(id) ?: return
        navigationHelper.navigateTo(BookDetailPage.Args.fromBook(book))
    }
}
