package com.lizina.vkapp.domain.appdetails

import javax.inject.Inject

class FetchAppDetailsUseCase @Inject constructor(
    private val repository: AppDetailsRepository,
) {
    suspend operator fun invoke(id: String) = repository.fetchAppDetails(id)
}