package com.yuudev.peminjamanruangkelas.navigation

sealed class Screen(val route:String){

    object Home : Screen("home")

    object Peminjaman : Screen("peminjaman")

    object Riwayat : Screen("riwayat")

    object Login : Screen("login")

    object Admin : Screen("admin")
}