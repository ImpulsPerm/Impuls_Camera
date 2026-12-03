package com.edurda77.login_screen

import com.edurda77.download_install.model.LastVersionApp


data class LoginState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val enableUpdate: Boolean = false,
    val currentVersion: String? = null,
    val isUpdating: Boolean = false,
    val percentUpdate: Int = 0,
    val release: LastVersionApp? = null,
)
