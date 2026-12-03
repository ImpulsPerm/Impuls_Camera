package com.edurda77.domain.model

data class MonitorStatusMessage(
    val code: Int,
    val id: String,
    val ke: String,
    val status: MonitorStatus
)
