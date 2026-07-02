package com.soma.bookpin.common.domain.favorite

import com.soma.bookpin.common.domain.base.BaseUseCase
import com.soma.bookpin.common.domain.helper.MessageHelper
import com.soma.bookpin.common.domain.helper.NavigationHelper
import com.soma.bookpin.common.domain.helper.ResourceHelper
import com.soma.bookpin.common.domain.helper.StringResource
import com.soma.bookpin.common.domain.message.IconType
import com.soma.bookpin.tti.TTIHelper
import javax.inject.Inject

class RemoveFavoriteItemUseCase @Inject constructor(
    private val favoriteRepository: FavoriteRepository,
    resourceHelper: ResourceHelper,
    messageHelper: MessageHelper,
    navigationHelper: NavigationHelper,
    ttiHelper: TTIHelper,
) : BaseUseCase(resourceHelper, messageHelper, navigationHelper, ttiHelper) {
    suspend operator fun invoke(url: String): Result<Unit> =
        runCatching { favoriteRepository.deleteFavoriteItem(url) }
            .onFailure {
                messageHelper.showSnackBar(
                    iconType = IconType.ERROR,
                    messageText = resourceHelper.getString(StringResource.FAVORITE_REMOVE_FAILED),
                )
            }
}
