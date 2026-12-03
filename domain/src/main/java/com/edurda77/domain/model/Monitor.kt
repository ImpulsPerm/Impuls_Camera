package com.edurda77.domain.model


data class Monitor(
    val code: String,
    val ext: String,
    val fps: Int,
    val height: Int,
    val host: String,
    val ke: String,
    val mid: String,
    val mode: String,
    val name: String,
    val path: String,
    val port: Int,
    val status: MonitorStatus,
    val streams: List<String>,
    val tags: String,
    val type: String,
    val width: Int
)
