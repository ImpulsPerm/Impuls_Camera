package com.edurda77.data.mapper

import com.edurda77.data.remote.dto.login.LoginDto
import com.edurda77.data.remote.dto.monitors.MonitorDto
import com.edurda77.data.remote.dto.video.MonitorVideoDto
import com.edurda77.domain.model.Monitor
import com.edurda77.domain.model.MonitorStatus
import com.edurda77.domain.model.User
import com.edurda77.domain.model.Video
import com.edurda77.domain.utils.convertByteToMbWithRound
import com.edurda77.domain.utils.formattedOutDate
import java.util.Calendar

fun LoginDto.convertToUser(password: String): User {
    return User(
        authToken = this.userDto.authToken,
        ke = this.userDto.ke,
        mail = this.userDto.mail,
        ok = this.userDto.ok,
        uid = this.userDto.uid,
        password = password,
        isAdmin = userDto.detailDto.monitorCreate == 1,
        lastAuthorization = Calendar.getInstance().timeInMillis
    )
}

fun List<MonitorDto>.convertToMonitors(): List<Monitor> {
    return this.map {
        it.convertToMonitor()
    }
}

fun MonitorDto.convertToMonitor(): Monitor {
    return Monitor(
        code = this.code ?: "",
        ext = this.ext,
        fps = this.fps,
        height = this.height,
        host = this.host,
        ke = this.ke,
        mid = this.mid,
        mode = this.mode,
        name = this.name,
        path = this.path,
        port = this.port,
        status = when (code) {
            "1" -> MonitorStatus.START
            "2" -> MonitorStatus.NOT_RECORD
            "3" -> MonitorStatus.RECORD
            "4" -> MonitorStatus.RESTART
            "5" -> MonitorStatus.STOP
            "6" -> MonitorStatus.STOP_IDL
            "7" -> MonitorStatus.OFFLINE
            else -> MonitorStatus.OFFLINE
        },
        streams = this.streams,
        tags = this.tags ?: "",
        type = this.type,
        width = this.width
    )
}

fun MonitorVideoDto.convertToVideos(): List<Video> {
    return this.videosDto.map { videoDto ->
        Video(
            ke = videoDto.ke,
            actionUrl = videoDto.actionUrl.substring(1),
            end = formattedOutDate(videoDto.end),
            mid = videoDto.mid,
            size = convertByteToMbWithRound(videoDto.size),
            time = formattedOutDate(videoDto.time)
        )
    }
}