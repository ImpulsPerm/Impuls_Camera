package com.edurda77.data.remote.dto.web_socket


import com.google.gson.annotations.SerializedName

data class MonitorUpdateResponse(
    @SerializedName("f")
    val f: String,
    @SerializedName("ke")
    val ke: String,
    @SerializedName("mid")
    val mid: String,
    @SerializedName("mon")
    val monDto: MonDto,
    @SerializedName("new")
    val new: Boolean
)