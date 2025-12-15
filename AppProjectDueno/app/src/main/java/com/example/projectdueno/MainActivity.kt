package com.example.projectdueno

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.example.projectdueno.data.api.RetrofitClient
import com.example.projectdueno.navigation.AppNavigation
import com.example.projectdueno.navigation.ScreenMap
import com.example.projectdueno.ui.theme.AppDuenoTheme
import com.example.projectdueno.ui.viewmodel.AuthViewModel
import com.example.projectdueno.ui.viewmodel.AddressViewModel
import com.example.projectdueno.ui.viewmodel.PetViewModel
import com.example.projectdueno.ui.viewmodel.WalkViewModel
import com.example.projectdueno.ui.viewmodel.WalkerViewModel

class MainActivity : ComponentActivity() {

    private lateinit var authViewModel: AuthViewModel
    private lateinit var petViewModel: PetViewModel
    private lateinit var walkViewModel: WalkViewModel
    private lateinit var walkerViewModel: WalkerViewModel
    private lateinit var addressViewModel: AddressViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        RetrofitClient.initialize(this)


        authViewModel = AuthViewModel()
        petViewModel = PetViewModel()
        walkViewModel = WalkViewModel()
        walkerViewModel = WalkerViewModel()
        addressViewModel = AddressViewModel()

        enableEdgeToEdge()

        setContent {
            AppDuenoTheme {
                val navController = rememberNavController()
                val authState by authViewModel.uiState.collectAsStateWithLifecycle()


                LaunchedEffect(Unit) {
                    authViewModel.checkAuthStatus()
                }


                val startDestination = if (authState.isLoggedIn) {
                    ScreenMap.Home.route
                } else {
                    ScreenMap.Login.route
                }

                AppNavigation(
                    navController = navController,
                    authViewModel = authViewModel,
                    petViewModel = petViewModel,
                    walkViewModel = walkViewModel,
                    walkerViewModel = walkerViewModel,
                    addressViewModel = addressViewModel,
                    startDestination = startDestination
                )
            }
        }
    }
}