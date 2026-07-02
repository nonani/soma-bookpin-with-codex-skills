package com.soma.bookpin.common.domain.favorite

import com.soma.bookpin.common.entity.favorite.FavoriteItemVO
import kotlinx.coroutines.flow.Flow

interface FavoriteRepository {
    fun getFavoriteItemsFlow(): Flow<List<FavoriteItemVO>>

    suspend fun createFavoriteItem(item: FavoriteItemVO)

    suspend fun deleteFavoriteItem(url: String)
}
