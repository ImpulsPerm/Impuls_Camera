package com.edurda77.domain.model

data class MonitorUpdateMessage (
    val ke: String,
    val mid: String,
    val new: Boolean,
    val ext: String,
    val fps: Int,
    val height: Int,
    val host: String,
    val mode: String,
    val name: String,
    val path: String,
    val port: Int,
    val tags: String,
    val type: String,
    val width: Int
)