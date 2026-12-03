package com.edurda77.data.remote.dto.video

import com.google.gson.annotations.SerializedName

data class LinksDto(
    @SerializedName("changeToRead")
    val changeToRead: String,
    @SerializedName("changeToUnread")
    val changeToUnread: String,
    @SerializedName("deleteVideo")
    val deleteVideo: String
)