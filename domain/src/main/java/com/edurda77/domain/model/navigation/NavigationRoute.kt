package com.edurda77.domain.model.navigation
import kotlinx.serialization.Serializable

@Serializable
sealed class NavigationRoute {
    @Serializable
    data object Login: NavigationRoute()
    @Serializable
    data object ListCameras: NavigationRoute()
    @Serializable
    data object Splash: NavigationRoute()
    @Serializable
    data class Camera(
        val id:String,
        val name: String,
        val host: String,
        val path: String,
        val port: Int,
    ): NavigationRoute()
}