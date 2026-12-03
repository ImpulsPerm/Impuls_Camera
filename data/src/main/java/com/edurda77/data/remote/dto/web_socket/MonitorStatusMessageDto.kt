package com.edurda77.data.remote.dto.web_socket


import com.google.gson.annotations.SerializedName

data class MonitorStatusMessageDto(
    @SerializedName("code")
    val code: Int,
    @SerializedName("f")
    val f: String,
    @SerializedName("id")
    val id: String,
    @SerializedName("ke")
    val ke: String,
    @SerializedName("status")
    val status: String
)