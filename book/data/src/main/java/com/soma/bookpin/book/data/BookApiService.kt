package com.soma.bookpin.book.data

import com.soma.bookpin.book.data.dto.BookSearchResponseDTO
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface BookApiService {
    @GET("v3/search/book")
    suspend fun searchBooks(
        @Query("query") query: String,
        @Query("sort") sort: String,
        @Query("page") page: Int,
        @Query("size") size: Int,
    ): Response<BookSearchResponseDTO>
}
