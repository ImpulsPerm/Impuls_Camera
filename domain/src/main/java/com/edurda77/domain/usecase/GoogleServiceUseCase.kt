package com.edurda77.domain.usecase

import com.edurda77.domain.repository.ServiceRepository

class GoogleServiceUseCase (
    private val serviceRepository: ServiceRepository
) {

    operator fun invoke(): Boolean = serviceRepository.isGooglePlayServicesAvailable()
}