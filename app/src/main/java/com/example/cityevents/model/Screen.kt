
package com.example.cityevents.model

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object List : Screen("list")
    // Ruta pentru editare primește ID-ul ca argument
    object Edit : Screen("edit/{itemId}") {
        fun createRoute(itemId: Int) = "edit/$itemId"
    }
}