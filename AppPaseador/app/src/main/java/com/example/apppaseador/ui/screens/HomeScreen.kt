package com.example.apppaseador.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.apppaseador.ui.viewmodel.AuthViewModel
import com.example.apppaseador.ui.viewmodel.WalkerViewModel
import com.example.apppaseador.ui.viewmodel.WalkerState
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    authViewModel: AuthViewModel,
    walkerViewModel: WalkerViewModel,
    walkViewModel: com.example.apppaseador.ui.viewmodel.WalkViewModel,
    onNavigateToWalks: () -> Unit,
    onNavigateToReviews: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val isAvailable by walkerViewModel.isAvailable.collectAsState()
    val walkerState by walkerViewModel.walkerState.collectAsState()
    val hasActiveWalks by walkViewModel.hasActiveWalks.collectAsState()
    var hasLocationPermission by remember { mutableStateOf(false) }
    var showError by remember { mutableStateOf<String?>(null) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        hasLocationPermission = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
    }

    LaunchedEffect(Unit) {
        hasLocationPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasLocationPermission) {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    // Observar errores del estado
    LaunchedEffect(walkerState) {
        if (walkerState is WalkerState.Error) {
            showError = (walkerState as WalkerState.Error).message
        }
    }

    // Send location every 3 minutes when available OR when there are active walks
    LaunchedEffect(isAvailable, hasActiveWalks, hasLocationPermission) {
        // Cargar paseos aceptados periódicamente para actualizar el estado de paseos activos
        while (isActive) {
            walkViewModel.loadAcceptedWalks()
            delay(30 * 1000) // Actualizar cada 30 segundos
        }
    }

    LaunchedEffect(isAvailable, hasActiveWalks, hasLocationPermission) {
        if ((isAvailable || hasActiveWalks) && hasLocationPermission) {
            while (isActive) {
                try {
                    val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
                    fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                        location?.let {
                            println("HomeScreen: Enviando ubicación: lat=${it.latitude}, lng=${it.longitude}")
                            walkerViewModel.updateLocation(it.latitude, it.longitude)
                        }
                    }
                } catch (_: SecurityException) {
                    // Handle permission error
                }
                delay(3 * 60 * 1000) // 3 minutes
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Inicio - Paseador") },
                actions = {
                    IconButton(onClick = {
                        authViewModel.logout()
                        onLogout()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Cerrar Sesión")
                    }
                }
            )
        },
        snackbarHost = {
            if (showError != null) {
                Snackbar(
                    action = {
                        TextButton(onClick = { showError = null }) {
                            Text("OK")
                        }
                    },
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(showError ?: "")
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Aplicación Paseador",
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.padding(bottom = 32.dp)
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Disponibilidad",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (isAvailable) "Disponible" else "No disponible",
                            style = MaterialTheme.typography.bodyLarge
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (walkerState is WalkerState.Loading) {
                                CircularProgressIndicator(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .padding(end = 8.dp),
                                    strokeWidth = 2.dp
                                )
                            }

                            Switch(
                                checked = isAvailable,
                                enabled = walkerState !is WalkerState.Loading,
                                onCheckedChange = { newValue ->
                                    if (newValue && !hasLocationPermission) {
                                        locationPermissionLauncher.launch(
                                            arrayOf(
                                                Manifest.permission.ACCESS_FINE_LOCATION,
                                                Manifest.permission.ACCESS_COARSE_LOCATION
                                            )
                                        )
                                    } else {
                                        walkerViewModel.updateAvailability(newValue)
                                    }
                                }
                            )
                        }
                    }

                    if (isAvailable && !hasLocationPermission) {
                        Text(
                            text = "Se requiere permiso de ubicación",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = onNavigateToWalks,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
            ) {
                Text("Mis Paseos", style = MaterialTheme.typography.titleMedium)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onNavigateToReviews,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
            ) {
                Text("Mis Reviews", style = MaterialTheme.typography.titleMedium)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onNavigateToProfile,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary
                )
            ) {
                Text("Mi Perfil", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

