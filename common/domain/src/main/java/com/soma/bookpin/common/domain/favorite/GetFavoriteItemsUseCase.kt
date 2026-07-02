package com.soma.bookpin.common.domain.favorite

import com.soma.bookpin.common.domain.base.BaseUseCase
import com.soma.bookpin.common.domain.helper.MessageHelper
import com.soma.bookpin.common.domain.helper.NavigationHelper
import com.soma.bookpin.common.domain.helper.ResourceHelper
import com.soma.bookpin.common.entity.favorite.FavoriteItemVO
import com.soma.bookpin.tti.TTIHelper
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetFavoriteItemsUseCase @Inject constructor(
    private val favoriteRepository: FavoriteRepository,
    resourceHelper: ResourceHelper,
    messageHelper: MessageHelper,
    navigationHelper: NavigationHelper,
    ttiHelper: TTIHelper,
) : BaseUseCase(resourceHelper, messageHelper, navigationHelper, ttiHelper) {
    operator fun invoke(): Flow<List<FavoriteItemVO>> =
        favoriteRepository.getFavoriteItemsFlow()
}
