package com.edurda77.domain.model

sealed class LocalAuthResult {
    data object LocalNotSession: LocalAuthResult()
    class  LocalSession(val user: User): LocalAuthResult()
}
