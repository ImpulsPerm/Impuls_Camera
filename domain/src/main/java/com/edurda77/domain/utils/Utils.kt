package com.edurda77.domain.utils

import com.edurda77.domain.model.Monitor
import com.edurda77.domain.model.MonitorDeleteMessage
import com.edurda77.domain.model.MonitorStatus
import com.edurda77.domain.model.MonitorStatusMessage
import com.edurda77.domain.model.MonitorUpdateMessage
import com.edurda77.domain.model.Period
import com.edurda77.domain.model.SizeScreen
import com.edurda77.domain.model.TypePeriodVideo
import java.text.SimpleDateFormat
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatterBuilder
import java.time.format.ResolverStyle
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

fun isValidEmail(email: String): Boolean {
    val emailRegex = Regex("^\\w+([.-]?\\w+)*@\\w+([.-]?\\w+)*(\\.\\w{2,3})+$")
    return email.matches(emailRegex)
}

fun filterMonitors(
    monitors: List<Monitor>,
    query: String,
    selectedGroup: String,
): List<Monitor> {

    return monitors
        .filter { it.tags == selectedGroup }
        .filter {
            it.name
                .contains(
                    other = query,
                    ignoreCase = true
                )
        }
}

fun filterGroupedMonitors(
    monitors: Map<String, List<Monitor>>,
    query: String,
): Map<String, List<Monitor>> {
    val filtered = monitors
        .mapValues { (_, monitors) ->
            monitors.filter {
                if (query.length < 4) {
                    it.name
                        .contains(
                            other = query,
                            ignoreCase = true
                        )
                            || it.mid.contains(
                        other = query,
                        ignoreCase = true
                    )
                } else {
                    it.name
                        .contains(
                            other = query,
                            ignoreCase = true
                        )
                            || it.mid.contains(
                        other = query,
                        ignoreCase = true
                    )
                            || it.host.contains(
                        other = query,
                        ignoreCase = true
                    )
                }
            }
        }
    //filtered.put(CLOSE_ALL, emptyList())
    return /*mapOf(CLOSE_ALL to emptyList<Monitor>()) +*/ filtered
}

fun formattedOutDate(unformattedDate: String): String {
    val zonedDateTime = ZonedDateTime.parse(unformattedDate)

    val formatter = DateTimeFormatterBuilder()
        .appendPattern(FORMAT_OUT_DATE)
        .toFormatter()
        .withZone(ZoneOffset.of("+05:00"))
        .withResolverStyle(ResolverStyle.STRICT)
    return zonedDateTime.format(formatter)
}

fun convertByteToMbWithRound(value: Int): Int {
    return value / (1024 * 1024)
}

fun formatDateOutput(
    millsDate: Long
): String {
    val sdf = SimpleDateFormat(OUT_DATE_TIME_FORMAT, Locale.US)
    sdf.timeZone = TimeZone.getTimeZone("UTC")
    val formattedDateTime = sdf.format(Date(millsDate))
    return "$formattedDateTime.000Z"
}

fun uiDateTimeFormat(dateTime: Long): String {
    val dateFormat = SimpleDateFormat(UI_DATE_FORMAT, Locale("ru", "RU"))
    return dateFormat.format(Date(dateTime))
}

fun calculatePeriod(typePeriod: TypePeriodVideo): Period {
    val currentTime = System.currentTimeMillis()
    val calendar = Calendar.getInstance()
    return when (typePeriod) {

        is TypePeriodVideo.CustomPeriod -> {
            Period(
                start = formatDateOutput(typePeriod.from),
                end = formatDateOutput(typePeriod.to)
            )
        }

        TypePeriodVideo.DayAgo -> {
            calendar.add(Calendar.DAY_OF_YEAR, -1)
            Period(
                start = formatDateOutput(calendar.timeInMillis),
                end = formatDateOutput(currentTime)
            )
        }

        TypePeriodVideo.HourAgo -> {
            calendar.add(Calendar.HOUR_OF_DAY, -1)
            Period(
                start = formatDateOutput(calendar.timeInMillis),
                end = formatDateOutput(currentTime)
            )
        }

        TypePeriodVideo.MonthAgo -> {
            calendar.add(Calendar.MONTH, -1)
            Period(
                start = formatDateOutput(calendar.timeInMillis),
                end = formatDateOutput(currentTime)
            )
        }

        TypePeriodVideo.ThreeDayAgo -> {
            calendar.add(Calendar.DAY_OF_YEAR, -3)
            Period(
                start = formatDateOutput(calendar.timeInMillis),
                end = formatDateOutput(currentTime)
            )
        }

        TypePeriodVideo.WeekAgo -> {
            calendar.add(Calendar.WEEK_OF_YEAR, -1)
            Period(
                start = formatDateOutput(calendar.timeInMillis),
                end = formatDateOutput(currentTime)
            )
        }
    }
}


fun convertDateFileFormat(
    dateString: String
): String {
    val inputFormatter = SimpleDateFormat(FORMAT_OUT_DATE, Locale.getDefault())
    val outputFormatter = SimpleDateFormat(FORMAT_OUT_FILE_DATE, Locale.getDefault())

    val date = inputFormatter.parse(dateString)
    return outputFormatter.format(date)
}

fun Int?.toSizeScreen(): SizeScreen {
    return when (this) {
        0 -> SizeScreen.FULL
        1 -> SizeScreen.ASPECT43
        2 -> SizeScreen.ASPECT169
        else -> SizeScreen.FULL
    }
}

fun updateMonitorStatus(
    monitors: Map<String, List<Monitor>>,
    statusMessage: MonitorStatusMessage
): Map<String, List<Monitor>> {
    return monitors.mapValues { (_, monitors) ->
        monitors.map { monitor ->
            if (monitor.mid == statusMessage.id && monitor.ke == statusMessage.ke) {
                monitor.copy(status = statusMessage.status)
            } else {
                monitor
            }
        }
    }
}

fun removeMonitor(
    monitors: Map<String, List<Monitor>>,
    removeMessage: MonitorDeleteMessage
): Map<String, List<Monitor>> {
    return monitors.mapValues { (_, monitors) ->
        monitors.filterNot { monitor ->
            monitor.mid == removeMessage.mid && monitor.ke == removeMessage.ke
        }
    }.filterValues { it.isNotEmpty() }
}

fun handleMonitorUpdate(
    monitors: Map<String, List<Monitor>>,
    monitorUpdateMessage: MonitorUpdateMessage
): Map<String, List<Monitor>> {
    val monitorMap = monitors.mapValues { (_, mn) -> mn.toMutableList() }.toMutableMap()
    if (monitorUpdateMessage.new) {
        val newMonitor = Monitor(
            ke = monitorUpdateMessage.ke,
            mid = monitorUpdateMessage.mid,
            name = monitorUpdateMessage.name,
            path = monitorUpdateMessage.path,
            status = MonitorStatus.START,
            tags = monitorUpdateMessage.tags,
            code = "1",
            ext = monitorUpdateMessage.ext,
            fps = monitorUpdateMessage.fps,
            height = monitorUpdateMessage.height,
            host = monitorUpdateMessage.host,
            mode = monitorUpdateMessage.mode,
            port = monitorUpdateMessage.port,
            streams = emptyList(),
            type = monitorUpdateMessage.type,
            width = monitorUpdateMessage.width
        )
        monitorMap.getOrPut(monitorUpdateMessage.tags) { mutableListOf() }.add(newMonitor)
        return monitorMap
    } else {
        return monitors.mapValues { (_, monitors) ->
            monitors.map { monitor ->
                if (monitor.mid == monitorUpdateMessage.mid && monitor.ke == monitorUpdateMessage.ke) {
                    monitor.copy(ke = monitorUpdateMessage.ke,
                        mid = monitorUpdateMessage.mid,
                        name = monitorUpdateMessage.name,
                        path = monitorUpdateMessage.path,
                        ext = monitorUpdateMessage.ext,
                        fps = monitorUpdateMessage.fps,
                        height = monitorUpdateMessage.height,
                        host = monitorUpdateMessage.host,
                        mode = monitorUpdateMessage.mode,
                        port = monitorUpdateMessage.port,
                        type = monitorUpdateMessage.type,
                        width = monitorUpdateMessage.width
                        )
                } else {
                    monitor
                }
            }
        }
    }
}

