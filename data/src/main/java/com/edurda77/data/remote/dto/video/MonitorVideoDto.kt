package com.edurda77.data.remote.dto.video

import com.google.gson.annotations.SerializedName


data class MonitorVideoDto(
    @SerializedName("endIsStartTo")
    val endIsStartTo: Boolean,
    @SerializedName("ok")
    val ok: Boolean,
    @SerializedName("videos")
    val videosDto: List<VideoDto>
)