package com.edurda77.data.remote.dto.login

import com.google.gson.annotations.SerializedName

data class UserDetailDto(
    @SerializedName("monitor_create")
    val monitorCreate: Int,
)
