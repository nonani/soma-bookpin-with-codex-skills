package com.soma.bookpin.book.presentation

import androidx.lifecycle.viewModelScope
import com.soma.bookpin.book.domain.BookUseCase
import com.soma.bookpin.common.domain.helper.NavigationHelper
import com.soma.bookpin.common.presentation.mvi.MviViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BookDetailViewModel @Inject constructor(
    private val bookUseCase: BookUseCase,
    private val navigationHelper: NavigationHelper,
) : MviViewModel<BookDetailIntent, BookDetailUIState, BookDetailReducerEvent>(BookDetailUIState.empty) {

    init {
        observeBookmarks()
    }

    override fun onIntent(intent: BookDetailIntent) {
        when (intent) {
            is BookDetailIntent.Load -> dispatch(BookDetailReducerEvent.BookLoaded(intent.args.toBookVO()))
            BookDetailIntent.ToggleBookmark -> toggleBookmark()
            BookDetailIntent.Back -> navigationHelper.navigateToBack()
        }
    }

    override fun reduce(
        state: BookDetailUIState,
        event: BookDetailReducerEvent,
    ): BookDetailUIState = when (event) {
        is BookDetailReducerEvent.BookLoaded -> state.copy(
            book = event.book,
            isBookmarked = event.book.id in state.bookmarkedIds,
        )

        is BookDetailReducerEvent.BookmarksChanged ->
            with(BookDetailUIState) { state.withBookmarks(event.ids) }
    }

    private fun observeBookmarks() {
        viewModelScope.launch {
            bookUseCase.getBookmarkedBooks()
                .map { books -> books.mapTo(HashSet(books.size)) { it.id } }
                .distinctUntilChanged()
                .collect { ids -> dispatch(BookDetailReducerEvent.BookmarksChanged(ids)) }
        }
    }

    private fun toggleBookmark() {
        val book = currentState.book
        if (book.id.isBlank()) return
        viewModelScope.launch {
            if (currentState.isBookmarked) {
                bookUseCase.removeBookmark(book.id)
            } else {
                bookUseCase.addBookmark(book)
            }
        }
    }
}
