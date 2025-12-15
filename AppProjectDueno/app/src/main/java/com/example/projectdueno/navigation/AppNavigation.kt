package com.example.projectdueno.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.projectdueno.ui.screens.*
import com.example.projectdueno.ui.viewmodel.AddressViewModel
import com.example.projectdueno.ui.viewmodel.AuthViewModel
import com.example.projectdueno.ui.viewmodel.PetViewModel
import com.example.projectdueno.ui.viewmodel.WalkViewModel
import com.example.projectdueno.ui.viewmodel.WalkerViewModel

@Composable
fun AppNavigation(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    petViewModel: PetViewModel,
    walkViewModel: WalkViewModel,
    walkerViewModel: WalkerViewModel,
    addressViewModel: AddressViewModel,
    startDestination: String
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // Auth
        composable(ScreenMap.Login.route) {
            LoginScreen(
                authViewModel = authViewModel,
                onNavigateToRegister = {
                    navController.navigate(ScreenMap.Register.route)
                },
                onNavigateToHome = {
                    navController.navigate(ScreenMap.Home.route) {
                        popUpTo(ScreenMap.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(ScreenMap.Register.route) {
            RegisterScreen(
                authViewModel = authViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToHome = {
                    navController.navigate(ScreenMap.Home.route) {
                        popUpTo(ScreenMap.Login.route) { inclusive = true }
                    }
                }
            )
        }

        // Home
        composable(ScreenMap.Home.route) {
            HomeScreen(
                authViewModel = authViewModel,
                onNavigateToMyPets = {
                    navController.navigate(ScreenMap.MyPets.route)
                },
                onNavigateToWalks = {
                    navController.navigate(ScreenMap.Walks.route)
                },
                onNavigateToProfile = {
                    navController.navigate(ScreenMap.Profile.route)
                },
                onLogout = {
                    navController.navigate(ScreenMap.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // Profile
        composable(ScreenMap.Profile.route) {
            ProfileScreen(
                authViewModel = authViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Pets
        composable(ScreenMap.MyPets.route) {
            MyPetsScreen(
                petViewModel = petViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToAddPet = {
                    navController.navigate(ScreenMap.AddEditPet.createRoute())
                },
                onNavigateToEditPet = { petId ->
                    navController.navigate(ScreenMap.AddEditPet.createRoute(petId))
                }
            )
        }

        composable(
            route = ScreenMap.AddEditPet.route,
            arguments = listOf(navArgument("petId") { type = NavType.IntType })
        ) { backStackEntry ->
            val petId = backStackEntry.arguments?.getInt("petId")
            AddEditPetScreen(
                petViewModel = petViewModel,
                petId = if (petId == 0) null else petId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Walks
        composable(ScreenMap.Walks.route) {
            WalksScreen(
                walkViewModel = walkViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToWalkDetail = { walkId ->
                    navController.navigate(ScreenMap.WalkDetail.createRoute(walkId))
                },
                onNavigateToNearbyWalkers = {
                    navController.navigate(ScreenMap.NearbyWalkers.route)
                }
            )
        }

        composable(
            route = ScreenMap.WalkDetail.route,
            arguments = listOf(navArgument("walkId") { type = NavType.IntType })
        ) { backStackEntry ->
            val walkId = backStackEntry.arguments?.getInt("walkId") ?: 0
            WalkDetailScreen(
                walkViewModel = walkViewModel,
                walkId = walkId,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToPhotos = { id ->
                    navController.navigate(ScreenMap.WalkPhotos.createRoute(id))
                },
                onNavigateToReview = { id ->
                    navController.navigate(ScreenMap.ReviewWalk.createRoute(id))
                },
                onNavigateToRoute = { id ->
                    navController.navigate(ScreenMap.WalkRoute.createRoute(id))
                }
            )
        }

        composable(
            route = ScreenMap.WalkPhotos.route,
            arguments = listOf(navArgument("walkId") { type = NavType.IntType })
        ) { backStackEntry ->
            val walkId = backStackEntry.arguments?.getInt("walkId") ?: 0
            WalkPhotosScreen(
                walkViewModel = walkViewModel,
                walkId = walkId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = ScreenMap.ReviewWalk.route,
            arguments = listOf(navArgument("walkId") { type = NavType.IntType })
        ) { backStackEntry ->
            val walkId = backStackEntry.arguments?.getInt("walkId") ?: 0
            ReviewWalkScreen(
                walkViewModel = walkViewModel,
                walkId = walkId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

         composable(
            route = ScreenMap.WalkRoute.route,
            arguments = listOf(navArgument("walkId") { type = NavType.IntType })
        ) { backStackEntry ->
            val walkId = backStackEntry.arguments?.getInt("walkId") ?: 0
            WalkRouteScreen(
                walkViewModel = walkViewModel,
                walkId = walkId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Walkers
        composable(ScreenMap.NearbyWalkers.route) {
            NearbyWalkersScreen(
                walkerViewModel = walkerViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToWalkerDetail = { walkerId ->
                    navController.navigate(ScreenMap.WalkerDetail.createRoute(walkerId))
                }
            )
        }

        composable(
            route = ScreenMap.WalkerDetail.route,
            arguments = listOf(navArgument("walkerId") { type = NavType.IntType })
        ) { backStackEntry ->
            val walkerId = backStackEntry.arguments?.getInt("walkerId") ?: 0
            WalkerDetailScreen(
                walkerViewModel = walkerViewModel,
                walkerId = walkerId,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToCreateWalk = { id ->
                    navController.navigate(ScreenMap.CreateWalk.createRoute(id))
                }
            )
        }

        composable(
            route = ScreenMap.CreateWalk.route,
            arguments = listOf(navArgument("walkerId") { type = NavType.IntType })
        ) { backStackEntry ->
            val walkerId = backStackEntry.arguments?.getInt("walkerId") ?: 0
            CreateWalkScreen(
                walkViewModel = walkViewModel,
                petViewModel = petViewModel,
                addressViewModel = addressViewModel,
                walkerId = walkerId,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToAddAddress = {
                    navController.navigate(ScreenMap.AddAddress.route)
                }
            )
        }

        // Addresses
        composable(ScreenMap.AddAddress.route) {
            AddAddressScreen(
                addressViewModel = addressViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}

