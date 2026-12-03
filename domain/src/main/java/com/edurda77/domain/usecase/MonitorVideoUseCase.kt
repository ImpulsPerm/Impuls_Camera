package com.edurda77.domain.usecase



import com.edurda77.domain.model.Video
import com.edurda77.domain.repository.RemoteRepository
import com.edurda77.domain.utils.DataError
import com.edurda77.domain.utils.ResultWork
import com.edurda77.domain.utils.calculatePeriod
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext


class MonitorVideoUseCase (
    private val remoteRepository: RemoteRepository,
){
    suspend operator fun invoke(
        token: String,
        group: String,
        monitor: String,
        periodVideo: com.edurda77.domain.model.TypePeriodVideo
    ): ResultWork<List<Video>, DataError> {
        val period = calculatePeriod(periodVideo)
        return withContext(Dispatchers.IO) {
            remoteRepository.getMonitorVideosByDate(
                end = period.end,
                group = group,
                monitor = monitor,
                start = period.start,
                token = token
            )
        }
    }
}