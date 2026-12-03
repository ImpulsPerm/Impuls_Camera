package com.edurda77.data.remote.dto.web_socket

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class BaseMessage (
    @SerializedName("f")
    val f: String,
)