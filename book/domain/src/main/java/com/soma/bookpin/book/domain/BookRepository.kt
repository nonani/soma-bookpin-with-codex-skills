package com.soma.bookpin.book.domain

import com.soma.bookpin.book.entity.BookSearchResultVO
import com.soma.bookpin.book.entity.BookSort
import com.soma.bookpin.book.entity.BookVO
import kotlinx.coroutines.flow.Flow

interface BookRepository {
    suspend fun searchBooks(
        query: String,
        page: Int,
        size: Int,
        sort: BookSort,
    ): BookSearchResultVO

    fun getBookmarkedBooksFlow(): Flow<List<BookVO>>

    suspend fun addBookmark(book: BookVO)

    suspend fun removeBookmark(id: String)
}
