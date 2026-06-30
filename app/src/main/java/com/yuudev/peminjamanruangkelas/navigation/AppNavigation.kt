package com.yuudev.peminjamanruangkelas.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.*
import com.yuudev.peminjamanruangkelas.screen.*
import com.yuudev.peminjamanruangkelas.utils.SessionManager

@Composable
fun AppNavigation() {

    val context = LocalContext.current

    val session =
        SessionManager(context)

    val navController =
        rememberNavController()

    val startRoute =

        if(session.isLogin())
            Screen.Admin.route
        else
            Screen.Home.route

    NavHost(
        navController = navController,
        startDestination = startRoute
    ) {

        composable(Screen.Home.route) {

            HomeScreen(

                onPeminjaman = {
                    navController.navigate(
                        Screen.Peminjaman.route
                    )
                },

                onRiwayat = {
                    navController.navigate(
                        Screen.Riwayat.route
                    )
                },

                onAdmin = {
                    navController.navigate(
                        Screen.Login.route
                    )
                }

            )

        }

        composable(Screen.Peminjaman.route) {

            PeminjamanScreen(
                navController
            )

        }

        composable(Screen.Riwayat.route) {

            RiwayatScreen()

        }

        composable(Screen.Login.route) {

            LoginAdminScreen(

                onLoginSuccess = {

                    navController.navigate(
                        Screen.Admin.route
                    ) {
                        popUpTo(
                            Screen.Login.route
                        ) {
                            inclusive = true
                        }
                    }

                }

            )

        }

        composable(Screen.Admin.route) {

            AdminScreen(
                navController
            )

        }

    }

}