package com.edurda77.impulscamera.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.edurda77.camera_screen.CameraScreen
import com.edurda77.domain.model.navigation.NavigationRoute
import com.edurda77.list_camers_screen.MonitorsScreenRoot
import com.edurda77.login_screen.LoginScreen
import com.edurda77.splash.SplashScreen

@Composable
fun NavController(
    startDestination: NavigationRoute = NavigationRoute.Splash,
) {

    val navController = rememberNavController()
    val configuration = LocalConfiguration.current

    NavHost(navController = navController, startDestination = startDestination) {
        composable<NavigationRoute.Splash> {
            SplashScreen(
                onGoToListCameras = {
                    navController.navigate(NavigationRoute.ListCameras)
                },
                onGoToLogin = {
                    navController.navigate(NavigationRoute.Login)
                }
            )
        }
        composable<NavigationRoute.Login> {
            LoginScreen(
                onGoToListCameras = {
                    navController.navigate(NavigationRoute.ListCameras)
                },
                configuration = configuration
            )
        }
        composable<NavigationRoute.Camera> {
            CameraScreen(
                configuration = configuration
            )
        }
        composable<NavigationRoute.ListCameras> {
            MonitorsScreenRoot(
                configuration = configuration,
                onGoToLogin = {
                    navController.navigate(NavigationRoute.Login)
                },
                onGoToCamera = { id, host, path, port, name ->
                    navController.navigate(
                        NavigationRoute.Camera(
                            id = id,
                            host = host,
                            path = path,
                            port = port,
                            name = name
                        )
                    )
                },
            )
        }
    }
}