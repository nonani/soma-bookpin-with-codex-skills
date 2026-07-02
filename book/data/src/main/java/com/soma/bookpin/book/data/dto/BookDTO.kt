package com.soma.bookpin.book.data.dto

import com.soma.bookpin.book.entity.BookSearchResultVO
import com.soma.bookpin.book.entity.BookVO
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BookSearchResponseDTO(
    val documents: List<BookDocumentDTO>? = null,
    val meta: BookMetaDTO? = null,
)

@Serializable
data class BookMetaDTO(
    @SerialName("is_end") val isEnd: Boolean? = null,
)

@Serializable
data class BookDocumentDTO(
    val title: String? = null,
    val contents: String? = null,
    val url: String? = null,
    val isbn: String? = null,
    val datetime: String? = null,
    val authors: List<String>? = null,
    val publisher: String? = null,
    val translators: List<String>? = null,
    val price: Int? = null,
    @SerialName("sale_price") val salePrice: Int? = null,
    val thumbnail: String? = null,
    val status: String? = null,
)

@Serializable
data class BookBookmarkDTO(
    val id: String? = null,
    val title: String? = null,
    val authors: List<String>? = null,
    val publisher: String? = null,
    val isbn: String? = null,
    val thumbnail: String? = null,
    val contents: String? = null,
    val url: String? = null,
    val datetime: String? = null,
    val price: Int? = null,
    val salePrice: Int? = null,
    val status: String? = null,
)

fun BookSearchResponseDTO.toSearchResultVO(): BookSearchResultVO = BookSearchResultVO(
    items = documents.orEmpty().map { it.toVO() },
    isEnd = meta?.isEnd ?: true,
)

fun BookDocumentDTO.toVO(): BookVO {
    val normalizedIsbn = isbn.orEmpty().trim()
    val normalizedUrl = url.orEmpty()
    return BookVO(
        id = normalizedIsbn.toBookId(normalizedUrl),
        title = title.cleanText(),
        authors = authors.orEmpty().filter { it.isNotBlank() },
        publisher = publisher.orEmpty(),
        isbn = normalizedIsbn,
        thumbnail = thumbnail.orEmpty(),
        contents = contents.cleanText(),
        url = normalizedUrl,
        datetime = datetime.orEmpty(),
        price = price ?: 0,
        salePrice = salePrice ?: 0,
        status = status.orEmpty(),
    )
}

fun BookBookmarkDTO.toVO(): BookVO = BookVO(
    id = id.orEmpty(),
    title = title.orEmpty(),
    authors = authors.orEmpty(),
    publisher = publisher.orEmpty(),
    isbn = isbn.orEmpty(),
    thumbnail = thumbnail.orEmpty(),
    contents = contents.orEmpty(),
    url = url.orEmpty(),
    datetime = datetime.orEmpty(),
    price = price ?: 0,
    salePrice = salePrice ?: 0,
    status = status.orEmpty(),
)

fun BookVO.toBookmarkDTO(): BookBookmarkDTO = BookBookmarkDTO(
    id = id,
    title = title,
    authors = authors,
    publisher = publisher,
    isbn = isbn,
    thumbnail = thumbnail,
    contents = contents,
    url = url,
    datetime = datetime,
    price = price,
    salePrice = salePrice,
    status = status,
)

private fun String?.cleanText(): String =
    orEmpty()
        .replace(Regex("<[^>]*>"), "")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace("&amp;", "&")
        .trim()

private fun String.toBookId(fallbackUrl: String): String {
    val parts = split(" ").filter { it.isNotBlank() }
    return parts.firstOrNull { it.length >= 13 }
        ?: parts.firstOrNull()
        ?: fallbackUrl
}
