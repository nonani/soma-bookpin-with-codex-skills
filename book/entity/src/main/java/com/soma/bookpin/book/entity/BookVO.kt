package com.soma.bookpin.book.entity

import kotlinx.serialization.Serializable

@Serializable
data class BookVO(
    val id: String = "",
    val title: String = "",
    val authors: List<String> = emptyList(),
    val publisher: String = "",
    val isbn: String = "",
    val thumbnail: String = "",
    val contents: String = "",
    val url: String = "",
    val datetime: String = "",
    val price: Int = 0,
    val salePrice: Int = 0,
    val status: String = "",
) {
    val displayPrice: Int get() = salePrice.takeIf { it > 0 } ?: price

    companion object {
        val empty: BookVO = BookVO()
    }
}

data class BookSearchResultVO(
    val items: List<BookVO> = emptyList(),
    val isEnd: Boolean = true,
)

enum class BookSort(val rawValue: String) {
    ACCURACY("accuracy"),
    LATEST("latest");
}
