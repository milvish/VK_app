package com.lizina.vkapp.data.local.mapper

import com.lizina.vkapp.data.local.entity.AppDetailsEntity
import com.lizina.vkapp.domain.appdetails.AppDetails
import com.lizina.vkapp.domain.appdetails.Category

fun AppDetailsEntity.toDomain(): AppDetails = AppDetails(
    id = id,
    name = name,
    developer = developer,
    category = Category.entries.firstOrNull { it.name == category } ?: Category.APP,
    ageRating = ageRating,
    size = size,
    iconUrl = iconUrl,
    screenshotUrlList = screenshotUrlList,
    description = description,
    isInWishlist = isInWishlist
)

fun AppDetails.toEntity(): AppDetailsEntity = AppDetailsEntity(
    id = id,
    name = name,
    developer = developer,
    category = category.name,
    ageRating = ageRating,
    size = size,
    iconUrl = iconUrl,
    screenshotUrlList = screenshotUrlList,
    description = description,
    isInWishlist = isInWishlist
)