package com.example.safeopsrafael.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.safeopsrafael.ui.viewmodel.InspectionViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    viewModel: InspectionViewModel,
    onNavigateToMap: () -> Unit,
    onLogout: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showAuditDialog by remember { mutableStateOf(false) }

    // Hallazgos detectados (puntos que no cumplen o tienen evidencia registrada)
    val failedItems = uiState.checklist.filter { !it.isCompliant || !it.photoUri.isNullOrBlank() }
    val compliantCount = uiState.checklist.count { it.isCompliant }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Panel de Administrador", fontWeight = FontWeight.Bold)
                        Text("Supervisión Global y Auditoría", style = MaterialTheme.typography.bodySmall)
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToMap) {
                        Icon(Icons.Default.Map, contentDescription = "Mapa GPS")
                    }
                    IconButton(onClick = onLogout) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Salir")
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAuditDialog = true },
                icon = { Icon(Icons.Default.VerifiedUser, contentDescription = null) },
                text = { Text("Dictamen Global") }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Resumen Ejecutivo (Tarjetas Material Design)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ElevatedCard(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Icon(Icons.Default.Warning, null, tint = MaterialTheme.colorScheme.error)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${failedItems.size}",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text("Hallazgos Reportados", style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    ElevatedCard(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Icon(Icons.Default.CheckCircle, null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "$compliantCount/${uiState.checklist.size}",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text("Puntos Aprobados", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Bitácora de Hallazgos con Evidencia GPS",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            if (failedItems.isEmpty()) {
                item {
                    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.FactCheck, null, modifier = Modifier.size(40.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Sin incidencias pendientes de revisión", fontWeight = FontWeight.SemiBold)
                            Text(
                                text = "Cumplimiento actual de planta: ${uiState.scorePercentage.toInt()}%",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            } else {
                items(failedItems) { item ->
                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(item.title, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                AssistChip(onClick = {}, label = { Text(item.criticality.name) })
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Norma: ${item.normativeCode} · Módulo: ${item.module.displayName}", style = MaterialTheme.typography.bodySmall)
                            if (item.notes.isNotBlank()) {
                                Text("Observación: ${item.notes}", style = MaterialTheme.typography.bodySmall)
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Hallazgo '${item.title}' validado y cerrado por Administrador.")
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Aprobar Cierre")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAuditDialog) {
        AlertDialog(
            onDismissRequest = { showAuditDialog = false },
            title = { Text("Emitir Dictamen de Planta") },
            text = { Text("¿Confirmas la validación administrativa de las inspecciones sincronizadas en Firebase y Room?") },
            confirmButton = {
                Button(onClick = {
                    showAuditDialog = false
                    scope.launch {
                        snackbarHostState.showSnackbar("Dictamen administrativo registrado en la nube.")
                    }
                }) {
                    Text("Confirmar Dictamen")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAuditDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}