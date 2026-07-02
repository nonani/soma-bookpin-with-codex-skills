package com.soma.bookpin.book.data

import com.soma.bookpin.book.data.dto.toBookmarkDTO
import com.soma.bookpin.book.data.dto.toSearchResultVO
import com.soma.bookpin.book.data.dto.toVO
import com.soma.bookpin.book.domain.BookRepository
import com.soma.bookpin.book.entity.BookSearchResultVO
import com.soma.bookpin.book.entity.BookSort
import com.soma.bookpin.book.entity.BookVO
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn

class BookRepositoryImpl(
    private val dataSource: BookDataSource,
    sharingScope: CoroutineScope,
) : BookRepository {
    private val sharedBookmarks: Flow<List<BookVO>> =
        dataSource.getBookmarkedBooksFlow()
            .map { items -> items.map { it.toVO() } }
            .shareIn(
                scope = sharingScope,
                started = SharingStarted.WhileSubscribed(5_000),
                replay = 1,
            )

    override suspend fun searchBooks(
        query: String,
        page: Int,
        size: Int,
        sort: BookSort,
    ): BookSearchResultVO =
        dataSource.searchBooks(
            query = query,
            sort = sort.rawValue,
            page = page,
            size = size,
        ).toSearchResultVO()

    override fun getBookmarkedBooksFlow(): Flow<List<BookVO>> = sharedBookmarks

    override suspend fun addBookmark(book: BookVO) {
        dataSource.addBookmark(book.toBookmarkDTO())
    }

    override suspend fun removeBookmark(id: String) {
        dataSource.removeBookmark(id)
    }
}
