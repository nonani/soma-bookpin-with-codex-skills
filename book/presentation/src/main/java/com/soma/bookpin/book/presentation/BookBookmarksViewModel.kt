package com.soma.bookpin.book.presentation

import androidx.lifecycle.viewModelScope
import com.soma.bookpin.book.domain.BookDetailPage
import com.soma.bookpin.book.domain.BookHomePage
import com.soma.bookpin.book.domain.BookUseCase
import com.soma.bookpin.common.domain.helper.NavigationHelper
import com.soma.bookpin.common.presentation.mvi.MviViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BookBookmarksViewModel @Inject constructor(
    private val bookUseCase: BookUseCase,
    private val navigationHelper: NavigationHelper,
) : MviViewModel<BookBookmarksIntent, BookBookmarksUIState, BookBookmarksReducerEvent>(
    BookBookmarksUIState.empty,
) {
    init {
        observeBookmarks()
    }

    override fun onIntent(intent: BookBookmarksIntent) {
        when (intent) {
            is BookBookmarksIntent.DeleteBookmark -> deleteBookmark(intent.id)
            is BookBookmarksIntent.OpenDetail -> openDetail(intent.id)
            BookBookmarksIntent.OpenExplore -> navigationHelper.navigateTo(BookHomePage)
        }
    }

    override fun reduce(
        state: BookBookmarksUIState,
        event: BookBookmarksReducerEvent,
    ): BookBookmarksUIState = when (event) {
        BookBookmarksReducerEvent.LoadingStarted -> state.copy(isLoading = true)
        is BookBookmarksReducerEvent.BookmarksLoaded -> BookBookmarksUIState.fromBooks(event.books)
    }

    private fun observeBookmarks() {
        dispatch(BookBookmarksReducerEvent.LoadingStarted)
        viewModelScope.launch {
            bookUseCase.getBookmarkedBooks()
                .distinctUntilChanged()
                .collect { books -> dispatch(BookBookmarksReducerEvent.BookmarksLoaded(books)) }
        }
    }

    private fun deleteBookmark(id: String) {
        viewModelScope.launch {
            bookUseCase.removeBookmark(id)
        }
    }

    private fun openDetail(id: String) {
        val book = currentState.rawBookById(id) ?: return
        navigationHelper.navigateTo(BookDetailPage.Args.fromBook(book))
    }
}
