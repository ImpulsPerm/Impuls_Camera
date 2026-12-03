package com.edurda77.data.remote.dto.web_socket


import com.google.gson.annotations.SerializedName

data class MonDto(
    @SerializedName("ext")
    val ext: String,
    @SerializedName("fps")
    val fps: Int,
    @SerializedName("height")
    val height: Int,
    @SerializedName("host")
    val host: String,
    @SerializedName("ke")
    val ke: String,
    @SerializedName("mid")
    val mid: String,
    @SerializedName("mode")
    val mode: String,
    @SerializedName("name")
    val name: String,
    @SerializedName("path")
    val path: String,
    @SerializedName("port")
    val port: Int?,
    @SerializedName("protocol")
    val protocol: String,
    @SerializedName("tags")
    val tags: String,
    @SerializedName("type")
    val type: String,
    @SerializedName("width")
    val width: Int
)