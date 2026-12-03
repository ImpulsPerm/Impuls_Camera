package com.edurda77.domain.usecase


import com.edurda77.domain.model.Monitor
import com.edurda77.domain.repository.RemoteRepository
import com.edurda77.domain.utils.DataError
import com.edurda77.domain.utils.ResultWork


class MonitorsUseCase(
    private val remoteRepository: RemoteRepository,
) {


    suspend operator fun invoke(
        token: String,
        group: String,
    ): ResultWork<Map<String, List<Monitor>>, DataError> {
        return when (val resultLoad = remoteRepository.getMonitors(
            token = token,
            group = group
        )) {

            is ResultWork.Error -> {
                ResultWork.Error(resultLoad.error)
            }

            is ResultWork.Success -> {
                ResultWork.Success(resultLoad.data.groupBy { it.tags })
            }
        }
    }
}