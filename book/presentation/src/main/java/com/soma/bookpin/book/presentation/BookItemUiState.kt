package com.soma.bookpin.book.presentation

import com.soma.bookpin.book.entity.BookVO
import java.text.NumberFormat
import java.util.Locale

data class BookItemUiState(
    val id: String,
    val title: String,
    val authorsText: String,
    val publisherText: String,
    val thumbnail: String,
    val priceText: String,
    val statusText: String,
    val isBookmarked: Boolean,
)

internal fun BookVO.toItemUiState(bookmarkedIds: Set<String>): BookItemUiState = BookItemUiState(
    id = id,
    title = title.ifBlank { "제목 없음" },
    authorsText = authors.toAuthorsText(),
    publisherText = publisher.ifBlank { "출판사 정보 없음" },
    thumbnail = thumbnail,
    priceText = displayPrice.toPriceText(),
    statusText = status.ifBlank { "상태 정보 없음" },
    isBookmarked = id in bookmarkedIds,
)

internal fun List<String>.toAuthorsText(): String =
    filter { it.isNotBlank() }.joinToString(", ").ifBlank { "저자 정보 없음" }

internal fun Int.toPriceText(): String =
    if (this > 0) "${NumberFormat.getNumberInstance(Locale.KOREA).format(this)}원" else "가격 정보 없음"

internal fun String.toPublishedDateText(): String {
    val date = takeIf { it.length >= DATE_LENGTH }?.take(DATE_LENGTH).orEmpty()
    return date.replace("-", ".").ifBlank { "날짜 정보 없음" }
}

private const val DATE_LENGTH = 10
