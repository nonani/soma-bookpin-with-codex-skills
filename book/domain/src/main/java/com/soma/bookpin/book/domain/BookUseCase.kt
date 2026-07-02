package com.soma.bookpin.book.domain

import com.soma.bookpin.book.entity.BookSearchResultVO
import com.soma.bookpin.book.entity.BookSort
import com.soma.bookpin.book.entity.BookVO
import com.soma.bookpin.common.domain.base.BaseUseCase
import com.soma.bookpin.common.domain.helper.MessageHelper
import com.soma.bookpin.common.domain.helper.NavigationHelper
import com.soma.bookpin.common.domain.helper.ResourceHelper
import com.soma.bookpin.tti.TTIHelper
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class BookUseCase @Inject constructor(
    private val repository: BookRepository,
    resourceHelper: ResourceHelper,
    messageHelper: MessageHelper,
    navigationHelper: NavigationHelper,
    ttiHelper: TTIHelper,
) : BaseUseCase(resourceHelper, messageHelper, navigationHelper, ttiHelper) {

    suspend fun searchBooks(
        query: String,
        page: Int,
        size: Int = DEFAULT_PAGE_SIZE,
        sort: BookSort = BookSort.ACCURACY,
    ): BookSearchResultVO = repository.searchBooks(query, page, size, sort)

    fun getBookmarkedBooks(): Flow<List<BookVO>> = repository.getBookmarkedBooksFlow()

    suspend fun addBookmark(book: BookVO): Result<Unit> =
        runCatching { repository.addBookmark(book) }

    suspend fun removeBookmark(id: String): Result<Unit> =
        runCatching { repository.removeBookmark(id) }

    companion object {
        const val DEFAULT_PAGE_SIZE = 20
    }
}
