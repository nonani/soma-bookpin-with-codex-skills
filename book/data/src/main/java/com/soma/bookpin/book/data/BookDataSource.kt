package com.soma.bookpin.book.data

import com.soma.bookpin.book.data.dto.BookBookmarkDTO
import com.soma.bookpin.book.data.dto.BookSearchResponseDTO
import com.soma.bookpin.book.data.local.BookBookmarkStorage
import com.soma.bookpin.common.data.BaseRemoteDataSource
import kotlinx.coroutines.flow.Flow

class BookDataSource(
    private val apiService: BookApiService,
    private val bookmarkStorage: BookBookmarkStorage,
) : BaseRemoteDataSource() {
    suspend fun searchBooks(
        query: String,
        sort: String,
        page: Int,
        size: Int,
    ): BookSearchResponseDTO = checkResponse(
        apiService.searchBooks(
            query = query,
            sort = sort,
            page = page,
            size = size,
        )
    )

    fun getBookmarkedBooksFlow(): Flow<List<BookBookmarkDTO>> =
        bookmarkStorage.observeBookmarks()

    suspend fun addBookmark(book: BookBookmarkDTO) {
        bookmarkStorage.insert(book)
    }

    suspend fun removeBookmark(id: String) {
        bookmarkStorage.deleteById(id)
    }
}
