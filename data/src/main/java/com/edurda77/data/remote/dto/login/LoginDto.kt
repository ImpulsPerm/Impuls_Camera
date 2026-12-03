package com.edurda77.data.remote.dto.login


import com.google.gson.annotations.SerializedName

data class LoginDto(
    @SerializedName("\$user")
    val userDto: UserDto
)