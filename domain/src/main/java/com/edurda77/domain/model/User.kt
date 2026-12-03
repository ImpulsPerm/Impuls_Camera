package com.edurda77.domain.model

data class User (
    val authToken: String,
    val ke: String,
    val mail: String,
    val ok: Boolean,
    val isAdmin: Boolean,
    val uid: String,
    val password: String,
    val lastAuthorization: Long,
)