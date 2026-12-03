package com.edurda77.data.handler


import com.edurda77.domain.utils.DataError
import com.edurda77.domain.utils.ResultWork
import retrofit2.HttpException
import java.net.UnknownHostException

suspend fun <D> handleResponse(data: suspend () -> D): ResultWork<D, DataError.Network> {
    return try {
        ResultWork.Success(data())

    }
    catch (e: HttpException) {
        when (e.code()) {
            400 -> ResultWork.Error(DataError.Network.BAD_REQUEST)
            401 -> ResultWork.Error(DataError.Network.UNAUTHORIZED)
            in 500..599 ->  ResultWork.Error(DataError.Network.SERVER_ERROR)
            else -> ResultWork.Error(DataError.Network.UNKNOWN)
        }
    }
    catch (e: UnknownHostException) {
        e.printStackTrace()
        ResultWork.Error(DataError.Network.NO_INTERNET)
    }
    catch (e: Exception) {
        e.printStackTrace()
        ResultWork.Error(DataError.Network.UNKNOWN)
    }
}
