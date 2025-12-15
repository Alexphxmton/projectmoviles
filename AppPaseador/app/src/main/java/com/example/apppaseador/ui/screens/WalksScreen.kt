package com.example.apppaseador.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.apppaseador.data.model.Walk
import com.example.apppaseador.ui.viewmodel.WalkListState
import com.example.apppaseador.ui.viewmodel.WalkViewModel
import com.example.apppaseador.ui.viewmodel.WalkActionState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalksScreen(
    walkViewModel: WalkViewModel,
    onNavigateToDetail: (Int) -> Unit,
    onNavigateBack: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }

    val pendingWalks by walkViewModel.pendingWalks.collectAsState()
    val acceptedWalks by walkViewModel.acceptedWalks.collectAsState()
    val walkHistory by walkViewModel.walkHistory.collectAsState()
    val actionState by walkViewModel.walkActionState.collectAsState()

    LaunchedEffect(Unit) {
        walkViewModel.loadPendingWalks()
        walkViewModel.loadAcceptedWalks()
        walkViewModel.loadWalkHistory()
    }

    LaunchedEffect(actionState) {
        if (actionState is WalkActionState.Success) {
            walkViewModel.resetActionState()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis Paseos") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Pendientes") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Aceptados") }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Historial") }
                )
            }

            when (selectedTab) {
                0 -> WalkList(
                    state = pendingWalks,
                    isPending = true,
                    onWalkClick = { walk ->
                        walkViewModel.setSelectedWalk(walk)
                        onNavigateToDetail(walk.id)
                    },
                    onAccept = { walkViewModel.acceptWalk(it) },
                    onReject = { walkViewModel.rejectWalk(it) }
                )
                1 -> WalkList(
                    state = acceptedWalks,
                    isPending = false,
                    onWalkClick = { walk ->
                        walkViewModel.setSelectedWalk(walk)
                        onNavigateToDetail(walk.id)
                    }
                )
                2 -> WalkList(
                    state = walkHistory,
                    isPending = false,
                    onWalkClick = { walk ->
                        walkViewModel.setSelectedWalk(walk)
                        onNavigateToDetail(walk.id)
                    }
                )
            }
        }
    }
}

@Composable
fun WalkList(
    state: WalkListState,
    isPending: Boolean,
    onWalkClick: (Walk) -> Unit,
    onAccept: ((Int) -> Unit)? = null,
    onReject: ((Int) -> Unit)? = null
) {
    when (state) {
        is WalkListState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
        is WalkListState.Success -> {
            if (state.walks.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No hay paseos")
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.walks) { walk ->
                        WalkItem(
                            walk = walk,
                            isPending = isPending,
                            onClick = { onWalkClick(walk) },
                            onAccept = { onAccept?.invoke(walk.id) },
                            onReject = { onReject?.invoke(walk.id) }
                        )
                    }
                }
            }
        }
        is WalkListState.Error -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = state.message,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
        else -> {}
    }
}

@Composable
fun WalkItem(
    walk: Walk,
    isPending: Boolean,
    onClick: () -> Unit,
    onAccept: (() -> Unit)? = null,
    onReject: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                walk.pet?.photo?.let { photoUrl ->
                    AsyncImage(
                        model = photoUrl,
                        contentDescription = "Foto de mascota",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(64.dp)
                            .padding(end = 16.dp)
                            .clip(CircleShape)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = walk.pet?.name ?: "Mascota desconocida",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Raza: ${walk.pet?.breed ?: "N/A"}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Fecha: ${walk.scheduled_date ?: "N/A"}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "Hora: ${walk.scheduled_time ?: "N/A"}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "Estado: ${walk.status ?: "Desconocido"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = when (walk.status) {
                            "pending" -> MaterialTheme.colorScheme.secondary
                            "accepted" -> MaterialTheme.colorScheme.primary
                            "in_progress" -> MaterialTheme.colorScheme.tertiary
                            "completed" -> MaterialTheme.colorScheme.outline
                            else -> MaterialTheme.colorScheme.onSurface
                        }
                    )
                }
            }

            if (isPending && onAccept != null && onReject != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onReject,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Rechazar")
                    }
                    Button(
                        onClick = onAccept,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Aceptar")
                    }
                }
            }
        }
    }
}

