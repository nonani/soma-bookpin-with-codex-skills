package com.soma.bookpin.common.domain.base

import com.soma.bookpin.common.domain.error.HttpResponseException
import com.soma.bookpin.common.domain.helper.MessageHelper
import com.soma.bookpin.common.domain.helper.NavigationHelper
import com.soma.bookpin.common.domain.helper.ResourceHelper
import com.soma.bookpin.tti.TTIHelper

open class BaseUseCase(
    protected open val resourceHelper: ResourceHelper,
    protected open val messageHelper: MessageHelper,
    protected open val navigationHelper: NavigationHelper,
    protected open val ttiHelper: TTIHelper,
) {

    fun executeCommonErrorHanding(e: HttpResponseException) {
        when (e.rawCode) {
            401 -> {
                messageHelper.showOneButtonDialog(
                    cantIgnore = true,
                    descText = "Session expired. Please login again.",
                    buttonText = "Move to login",
                    onClickButton = {
//                        navigationHelper.navigateTo(AppPage.Intro)
                    }
                )
            }

            404 -> {
                messageHelper.showOneButtonDialog(
                    cantIgnore = true,
                    descText = "This feature is not currently available in the app version.",
                    buttonText = "Move to back",
                    onClickButton = {
                        navigationHelper.navigateToBack()
                    }
                )
            }

            else -> {
                messageHelper.showOneButtonDialog(
                    titleText = "A temporary error occurred.",
                    descText = "error status : ${e.print()}",
                )
            }
        }
    }
}