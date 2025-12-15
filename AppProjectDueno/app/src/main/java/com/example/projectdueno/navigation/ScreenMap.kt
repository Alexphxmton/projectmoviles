package com.example.projectdueno.navigation

sealed class ScreenMap(val route: String) {
    object Login : ScreenMap("login")
    object Register : ScreenMap("register")
    object Home : ScreenMap("home")
    object Profile : ScreenMap("profile")
    object MyPets : ScreenMap("my_pets")
    object AddEditPet : ScreenMap("add_edit_pet/{petId}") {
        fun createRoute(petId: Int? = null) = if (petId != null) "add_edit_pet/$petId" else "add_edit_pet/0"
    }
    object Walks : ScreenMap("walks")
    object WalkDetail : ScreenMap("walk_detail/{walkId}") {
        fun createRoute(walkId: Int) = "walk_detail/$walkId"
    }
    object NearbyWalkers : ScreenMap("nearby_walkers")
    object WalkerDetail : ScreenMap("walker_detail/{walkerId}") {
        fun createRoute(walkerId: Int) = "walker_detail/$walkerId"
    }
    object CreateWalk : ScreenMap("create_walk/{walkerId}") {
        fun createRoute(walkerId: Int) = "create_walk/$walkerId"
    }
    object WalkPhotos : ScreenMap("walk_photos/{walkId}") {
        fun createRoute(walkId: Int) = "walk_photos/$walkId"
    }
    object ReviewWalk : ScreenMap("review_walk/{walkId}") {
        fun createRoute(walkId: Int) = "review_walk/$walkId"
    }
    object WalkRoute : ScreenMap("walk_route/{walkId}") {
        fun createRoute(walkId: Int) = "walk_route/$walkId"
    }
    object AddAddress : ScreenMap("add_address")
}

