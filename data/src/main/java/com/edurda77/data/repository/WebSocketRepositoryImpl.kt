package com.edurda77.data.repository

import com.edurda77.data.remote.dto.web_socket.AuthMessage
import com.edurda77.data.remote.dto.web_socket.BaseMessage
import com.edurda77.data.remote.dto.web_socket.MonitorDeleteResponse
import com.edurda77.data.remote.dto.web_socket.MonitorStatusMessageDto
import com.edurda77.data.remote.dto.web_socket.MonitorUpdateResponse
import com.edurda77.domain.model.Message
import com.edurda77.domain.model.MonitorDeleteMessage
import com.edurda77.domain.model.MonitorStatus
import com.edurda77.domain.model.MonitorStatusMessage
import com.edurda77.domain.model.MonitorUpdateMessage
import com.edurda77.domain.repository.WebSocketRepository
import com.edurda77.domain.utils.DataError
import com.edurda77.domain.utils.INIT_VALUE
import com.edurda77.domain.utils.MONITOR_DELETE
import com.edurda77.domain.utils.MONITOR_EDIT
import com.edurda77.domain.utils.MONITOR_STATUS
import com.edurda77.domain.utils.PING_INTERVAL
import com.edurda77.domain.utils.ResultWork
import com.edurda77.domain.utils.SID
import com.edurda77.domain.utils.URL_WEB_SOCKET
import com.edurda77.domain.utils.WEB_SOCKET_GOODBYE
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener


class WebSocketRepositoryImpl(
    private val client: OkHttpClient
) : WebSocketRepository {
    private var webSocket: WebSocket? = null
    private fun firstRequest(): Request {
        return Request.Builder()
            .url(URL_WEB_SOCKET)
            .build().newBuilder()
            .build()
    }

    override suspend fun getLiveData(
        auth: String,
        ke: String,
        uid: String,
    ): Flow<ResultWork<Message, DataError.Network>> {
        return withContext(Dispatchers.IO) {
            webSocket?.cancel()
            callbackFlow {
                webSocket = client.newWebSocket(
                    firstRequest(),
                    object : WebSocketListener() {

                        override fun onFailure(
                            webSocket: WebSocket,
                            t: Throwable,
                            response: Response?
                        ) {
                            super.onFailure(webSocket, t, response)
                            t.printStackTrace()
                            //trySend(ResultWork.Error(DataError.Network.SERVER_ERROR))
                        }

                        override fun onMessage(webSocket: WebSocket, text: String) {
                            super.onMessage(webSocket, text)
                            if (text.contains(SID) && text.contains(PING_INTERVAL)) {
                                val authMessage = AuthMessage(
                                    auth = auth,
                                    ke = ke,
                                    uid = uid,
                                    f = INIT_VALUE
                                )
                                webSocket.send("40")
                                webSocket.send("42[\"f\", ${toJson(authMessage)}]")
                            } else if (text == "2") {
                                webSocket.send("3")
                            } else if (text.startsWith("42[\"f\"")) {
                                val jsonString = getSubString(text)
                                if (jsonString.contains("\"f\":")) {
                                    val baseMessage = fromJson<BaseMessage>(jsonString)
                                    when (baseMessage.f) {
                                        MONITOR_STATUS -> {
                                            val monitorStatus =
                                                fromJson<MonitorStatusMessageDto>(jsonString)
                                            trySend(
                                                ResultWork.Success(
                                                    Message.Status(
                                                        MonitorStatusMessage(
                                                            code = monitorStatus.code,
                                                            id = monitorStatus.id,
                                                            ke = monitorStatus.ke,
                                                            status = when (monitorStatus.code) {
                                                                1 -> MonitorStatus.START
                                                                2 -> MonitorStatus.NOT_RECORD
                                                                3 -> MonitorStatus.RECORD
                                                                4 -> MonitorStatus.RESTART
                                                                5 -> MonitorStatus.STOP
                                                                6 -> MonitorStatus.STOP_IDL
                                                                7 -> MonitorStatus.OFFLINE
                                                                else -> MonitorStatus.OFFLINE
                                                            }
                                                        )
                                                    )
                                                )
                                            )
                                        }

                                        MONITOR_EDIT -> {
                                            val monitorUpdate =
                                                fromJson<MonitorUpdateResponse>(jsonString)
                                            trySend(
                                                ResultWork.Success(
                                                    Message.UpdateMonitor(
                                                        MonitorUpdateMessage(
                                                            ke = monitorUpdate.ke,
                                                            mid = monitorUpdate.mid,
                                                            new = monitorUpdate.new,
                                                            ext = monitorUpdate.monDto.ext,
                                                            fps = monitorUpdate.monDto.fps,
                                                            height = monitorUpdate.monDto.height,
                                                            host = monitorUpdate.monDto.host,
                                                            mode = monitorUpdate.monDto.mode,
                                                            name = monitorUpdate.monDto.name,
                                                            path = monitorUpdate.monDto.path,
                                                            port = monitorUpdate.monDto.port?:0,
                                                            tags = monitorUpdate.monDto.tags,
                                                            type = monitorUpdate.monDto.type,
                                                            width = monitorUpdate.monDto.width
                                                        )
                                                    )
                                                )
                                            )
                                        }

                                        MONITOR_DELETE -> {
                                            val monitorDelete =
                                                fromJson<MonitorDeleteResponse>(jsonString)
                                            trySend(
                                                ResultWork.Success(
                                                    Message.RemoveMonitor(
                                                        MonitorDeleteMessage(
                                                            ke = monitorDelete.ke,
                                                            mid = monitorDelete.mid,
                                                            uid = monitorDelete.uid
                                                        )
                                                    )
                                                )
                                            )
                                        }
                                    }
                                }
                            }

                        }
                    })


                awaitClose {
                    webSocket?.close(1000, WEB_SOCKET_GOODBYE)
                }
            }
        }
    }


    override fun closeWebSocket() {
        webSocket?.close(1000, WEB_SOCKET_GOODBYE)
    }

}

private inline fun <reified T> fromJson(json: String): T {
    val gson = Gson()
    return gson.fromJson(json, T::class.java)
}

private inline fun <reified T> toJson(value: T): String {
    val gson = Gson()
    return gson.toJson(value, T::class.java)
}

private fun getSubString(input: String): String {
    val jsonStart = input.indexOf('{')
    val jsonEnd = input.lastIndexOf('}')
    return input.substring(jsonStart, jsonEnd + 1)
}
