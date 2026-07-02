package com.soma.bookpin.book.data

import android.content.Context
import com.soma.bookpin.book.data.local.BookBookmarkStorage
import com.soma.bookpin.book.domain.BookRepository
import com.soma.bookpin.common.domain.coroutine.IoScope
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.serialization.json.Json
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object BookDataModule {
    private const val PREFS_NAME = "bookpin_prefs"

    private val localJson: Json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    @Provides
    @Singleton
    fun provideBookRepository(
        dataSource: BookDataSource,
        @IoScope sharingScope: CoroutineScope,
    ): BookRepository = BookRepositoryImpl(dataSource, sharingScope)

    @Provides
    @Singleton
    fun provideBookDataSource(
        apiService: BookApiService,
        bookmarkStorage: BookBookmarkStorage,
    ): BookDataSource = BookDataSource(apiService, bookmarkStorage)

    @Provides
    @Singleton
    fun provideBookBookmarkStorage(@ApplicationContext context: Context): BookBookmarkStorage =
        BookBookmarkStorage(
            sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE),
            json = localJson,
        )

    @Provides
    @Singleton
    fun provideBookApiService(retrofit: Retrofit): BookApiService =
        retrofit.create(BookApiService::class.java)
}
