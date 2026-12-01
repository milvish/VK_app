package com.lizina.vkapp.domain.appdetails

import kotlinx.coroutines.flow.Flow

interface AppDetailsRepository {
    suspend fun getSimilarApps(): List<SimilarApp>
    suspend fun getApps(): List<AppDetails>
    suspend fun loadRatingsSequentially(ids: List<String>): Map<String, Float>
    suspend fun loadRatingsInParallel(ids: List<String>): Map<String, Float>

    fun observeAppDetails(id: String): Flow<AppDetails?>
    suspend fun toggleWishlist(id: String)
    suspend fun fetchAppDetails(id: String)
}