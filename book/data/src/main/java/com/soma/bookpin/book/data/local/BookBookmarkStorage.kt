package com.soma.bookpin.book.data.local

import android.content.SharedPreferences
import androidx.core.content.edit
import com.soma.bookpin.book.data.dto.BookBookmarkDTO
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class BookBookmarkStorage(
    private val sharedPreferences: SharedPreferences,
    private val json: Json,
) {
    private val writeMutex = Mutex()

    fun observeBookmarks(): Flow<List<BookBookmarkDTO>> = callbackFlow {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { prefs, changedKey ->
            if (changedKey == KEY_BOOKMARKED_BOOKS) {
                trySend(prefs.getString(changedKey, null).decodeBookmarks())
            }
        }
        sharedPreferences.registerOnSharedPreferenceChangeListener(listener)
        trySend(sharedPreferences.getString(KEY_BOOKMARKED_BOOKS, null).decodeBookmarks())
        awaitClose { sharedPreferences.unregisterOnSharedPreferenceChangeListener(listener) }
    }

    suspend fun insert(book: BookBookmarkDTO) = writeMutex.withLock {
        withContext(Dispatchers.IO) {
            val current = readBookmarks()
            val updated = buildList(current.size + 1) {
                add(book)
                current.forEach { if (it.id != book.id) add(it) }
            }
            writeBookmarks(updated)
        }
    }

    suspend fun deleteById(id: String) = writeMutex.withLock {
        withContext(Dispatchers.IO) {
            val current = readBookmarks()
            val updated = current.filterNot { it.id == id }
            if (updated.size != current.size) writeBookmarks(updated)
        }
    }

    private fun readBookmarks(): List<BookBookmarkDTO> =
        sharedPreferences.getString(KEY_BOOKMARKED_BOOKS, null).decodeBookmarks()

    private fun String?.decodeBookmarks(): List<BookBookmarkDTO> {
        if (isNullOrBlank()) return emptyList()
        return runCatching { json.decodeFromString<List<BookBookmarkDTO>>(this) }
            .getOrDefault(emptyList())
    }

    private fun writeBookmarks(items: List<BookBookmarkDTO>) {
        sharedPreferences.edit {
            putString(KEY_BOOKMARKED_BOOKS, json.encodeToString(items))
        }
    }

    companion object {
        private const val KEY_BOOKMARKED_BOOKS = "bookmarked_books"
    }
}
