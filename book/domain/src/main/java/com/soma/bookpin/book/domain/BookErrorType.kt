package com.soma.bookpin.book.domain

import com.soma.bookpin.common.domain.error.HttpErrorType

enum class BookErrorType(
    override val type: String,
    override val errorMsg: String,
    override val isHandledOnDomain: Boolean = true,
) : HttpErrorType {
    UNKNOWN(
        type = "api.book.unknown",
        errorMsg = "An unknown book API error occurred.",
        isHandledOnDomain = true,
    ),
}
