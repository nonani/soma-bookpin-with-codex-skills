package com.soma.bookpin.book.domain

import com.soma.bookpin.book.entity.BookVO
import com.soma.bookpin.common.domain.navigation.NavRoute
import com.soma.bookpin.common.domain.navigation.Page

object BookHomePage : Page {
    const val PATH = ""

    override fun toRoute(): NavRoute = NavRoute(PATH)
}

object BookBookmarksPage : Page {
    const val PATH = "/bookmarks"

    override fun toRoute(): NavRoute = NavRoute(PATH)
}

object BookDetailPage {
    const val PATH = "/book/detail"

    private const val KEY_ID = "id"
    private const val KEY_TITLE = "title"
    private const val KEY_AUTHORS = "authors"
    private const val KEY_PUBLISHER = "publisher"
    private const val KEY_ISBN = "isbn"
    private const val KEY_THUMBNAIL = "thumbnail"
    private const val KEY_CONTENTS = "contents"
    private const val KEY_URL = "url"
    private const val KEY_DATETIME = "datetime"
    private const val KEY_PRICE = "price"
    private const val KEY_SALE_PRICE = "salePrice"
    private const val KEY_STATUS = "status"

    data class Args(
        val id: String = "",
        val title: String = "",
        val authors: String = "",
        val publisher: String = "",
        val isbn: String = "",
        val thumbnail: String = "",
        val contents: String = "",
        val url: String = "",
        val datetime: String = "",
        val price: String = "0",
        val salePrice: String = "0",
        val status: String = "",
    ) : Page {
        override fun toRoute(): NavRoute = NavRoute(
            path = PATH,
            args = mapOf(
                KEY_ID to id,
                KEY_TITLE to title,
                KEY_AUTHORS to authors,
                KEY_PUBLISHER to publisher,
                KEY_ISBN to isbn,
                KEY_THUMBNAIL to thumbnail,
                KEY_CONTENTS to contents,
                KEY_URL to url,
                KEY_DATETIME to datetime,
                KEY_PRICE to price,
                KEY_SALE_PRICE to salePrice,
                KEY_STATUS to status,
            ),
        )

        fun toBookVO(): BookVO = BookVO(
            id = id,
            title = title,
            authors = authors.split(AUTHOR_SEPARATOR).filter { it.isNotBlank() },
            publisher = publisher,
            isbn = isbn,
            thumbnail = thumbnail,
            contents = contents,
            url = url,
            datetime = datetime,
            price = price.toIntOrNull() ?: 0,
            salePrice = salePrice.toIntOrNull() ?: 0,
            status = status,
        )

        companion object {
            fun from(args: Map<String, String>): Args = Args(
                id = args[KEY_ID].orEmpty(),
                title = args[KEY_TITLE].orEmpty(),
                authors = args[KEY_AUTHORS].orEmpty(),
                publisher = args[KEY_PUBLISHER].orEmpty(),
                isbn = args[KEY_ISBN].orEmpty(),
                thumbnail = args[KEY_THUMBNAIL].orEmpty(),
                contents = args[KEY_CONTENTS].orEmpty(),
                url = args[KEY_URL].orEmpty(),
                datetime = args[KEY_DATETIME].orEmpty(),
                price = args[KEY_PRICE] ?: "0",
                salePrice = args[KEY_SALE_PRICE] ?: "0",
                status = args[KEY_STATUS].orEmpty(),
            )

            fun fromBook(book: BookVO): Args = Args(
                id = book.id,
                title = book.title,
                authors = book.authors.joinToString(AUTHOR_SEPARATOR),
                publisher = book.publisher,
                isbn = book.isbn,
                thumbnail = book.thumbnail,
                contents = book.contents,
                url = book.url,
                datetime = book.datetime,
                price = book.price.toString(),
                salePrice = book.salePrice.toString(),
                status = book.status,
            )
        }
    }
}

private const val AUTHOR_SEPARATOR = "||"
