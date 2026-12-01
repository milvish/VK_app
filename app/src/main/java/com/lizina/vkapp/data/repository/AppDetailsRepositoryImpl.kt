package com.lizina.vkapp.data.repository

import android.util.Log
import com.lizina.vkapp.data.local.dao.AppDetailsDao
import com.lizina.vkapp.data.local.mapper.toDomain as entityToDomain
import com.lizina.vkapp.data.local.mapper.toEntity
import com.lizina.vkapp.data.mapper.toDomain as networkToDomain
import com.lizina.vkapp.data.network.VkAppApi
import com.lizina.vkapp.data.source.HardcodedAppsDataSource
import com.lizina.vkapp.domain.appdetails.AppDetails
import com.lizina.vkapp.domain.appdetails.AppDetailsRepository
import com.lizina.vkapp.domain.appdetails.SimilarApp
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class AppDetailsRepositoryImpl @Inject constructor(
    private val api: VkAppApi,
    private val source: HardcodedAppsDataSource,
    private val appDetailsDao: AppDetailsDao
) : AppDetailsRepository {

    override suspend fun fetchAppDetails(id: String) {
        val serverDetails = runCatching { api.getAppDetails(id).networkToDomain() }.getOrNull()
        if (serverDetails != null) {

            val existingEntity = appDetailsDao.getAppDetailsOnce(id)
            val isWishlisted = existingEntity?.isInWishlist ?: false

            appDetailsDao.insertAppDetails(serverDetails.toEntity().copy(isInWishlist = isWishlisted))
            return
        }

        val catalogItem = runCatching {
            api.getCatalog().firstOrNull { it.id == id }?.networkToDomain()
        }.getOrNull()
        if (catalogItem != null) {
            val existingEntity = appDetailsDao.getAppDetailsOnce(id)
            val isWishlisted = existingEntity?.isInWishlist ?: false

            appDetailsDao.insertAppDetails(catalogItem.toEntity().copy(isInWishlist = isWishlisted))
            return
        }

        throw NoSuchElementException("Приложение с id=$id не найдено")
    }

    override fun observeAppDetails(id: String): Flow<AppDetails?> =
        appDetailsDao.getAppDetails(id)
            .map { entity -> entity?.entityToDomain() }

    override suspend fun toggleWishlist(id: String) {
        val current = appDetailsDao.getAppDetailsOnce(id)
        if (current != null) {
            appDetailsDao.updateWishlistStatus(id, !current.isInWishlist)
        } else {
            Log.e("Repo", "Нельзя переключить статус: приложения $id нет в БД")
        }
    }

    override suspend fun getSimilarApps(): List<SimilarApp> =
        source.similarApps.map { it.networkToDomain() }

    override suspend fun getApps(): List<AppDetails> =
        api.getCatalog().map { it.networkToDomain() }

    override suspend fun loadRatingsSequentially(ids: List<String>): Map<String, Float> {
        val result = linkedMapOf<String, Float>()
        for (id in ids) {
            result[id] = api.getRating(id)
        }
        return result
    }

    override suspend fun loadRatingsInParallel(ids: List<String>): Map<String, Float> =
        coroutineScope {
            ids.map { id ->
                async { id to api.getRating(id) }
            }.awaitAll().toMap()
        }
}