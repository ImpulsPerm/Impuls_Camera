package com.edurda77.data.remote.dto.login


import com.google.gson.annotations.SerializedName


data class UserDto(
    @SerializedName("auth_token")
    val authToken: String,
    @SerializedName("ke")
    val ke: String,
    @SerializedName("mail")
    val mail: String,
    @SerializedName("ok")
    val ok: Boolean,
    @SerializedName("uid")
    val uid: String,
    @SerializedName("details")
    val detailDto: UserDetailDto
)