package com.example.safeopsrafael.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    onLoginSuccess: (role: String) -> Unit // "INSPECTOR" o "ADMIN"
) {
    var isRegisterMode by remember { mutableStateOf(false) }
    var selectedRole by remember { mutableStateOf("INSPECTOR") } // "INSPECTOR" o "ADMIN"
    var fullName by remember { mutableStateOf("") }
    var emailOrUser by remember { mutableStateOf("L22280355@toluca.tecnm.mx") }
    var password by remember { mutableStateOf("123456") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var isAuthenticating by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Security,
                contentDescription = "Logo SafeOps",
                modifier = Modifier.size(72.dp),
                tint = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "SafeOps Inspection",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Gestión de Seguridad Industrial · Valle de Toluca",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Selector de Perfil: Usuario Final (Inspector) vs Administrador
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilterChip(
                    selected = selectedRole == "INSPECTOR",
                    onClick = {
                        selectedRole = "INSPECTOR"
                        emailOrUser = "L22280355@toluca.tecnm.mx"
                        password = "123456"
                        errorMessage = null
                    },
                    label = { Text("Inspector (Usuario)") },
                    leadingIcon = { Icon(Icons.Default.Engineering, null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = selectedRole == "ADMIN",
                    onClick = {
                        selectedRole = "ADMIN"
                        emailOrUser = "admin@safeops.com"
                        password = "123456"
                        errorMessage = null
                    },
                    label = { Text("Administrador") },
                    leadingIcon = { Icon(Icons.Default.AdminPanelSettings, null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isRegisterMode) "Crear Nueva Cuenta" else "Acceso al Sistema (${if (selectedRole == "ADMIN") "Supervisor" else "Campo"})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    if (isRegisterMode) {
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it; errorMessage = null },
                            label = { Text("Nombre Completo") },
                            leadingIcon = { Icon(Icons.Default.Person, null) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    OutlinedTextField(
                        value = emailOrUser,
                        onValueChange = { emailOrUser = it; errorMessage = null },
                        label = { Text("Correo Electrónico") },
                        leadingIcon = { Icon(Icons.Default.Email, null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it; errorMessage = null },
                        label = { Text("Contraseña") },
                        leadingIcon = { Icon(Icons.Default.Lock, null) },
                        trailingIcon = {
                            IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                                Icon(
                                    imageVector = if (isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = if (isPasswordVisible) "Ocultar" else "Mostrar"
                                )
                            }
                        },
                        singleLine = true,
                        visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                    )

                    // Opción de Recuperar Contraseña
                    if (!isRegisterMode) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(
                                onClick = {
                                    val targetEmail = emailOrUser.trim()
                                    if (targetEmail.isBlank()) {
                                        errorMessage = "Escribe tu correo para enviarte el enlace de recuperación."
                                    } else {
                                        FirebaseAuth.getInstance().sendPasswordResetEmail(targetEmail)
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Enlace de recuperación enviado a $targetEmail")
                                        }
                                    }
                                }
                            ) {
                                Text("¿Olvidaste tu contraseña?", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    if (errorMessage != null) {
                        Text(
                            text = errorMessage!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    // Botón Material Design con estado deshabilitado durante la autenticación
                    Button(
                        onClick = {
                            val inputUser = emailOrUser.trim()
                            val inputPass = password.trim()

                            if (inputUser.isBlank() || inputPass.isBlank()) {
                                errorMessage = "Completa todos los campos obligatorios."
                                return@Button
                            }
                            if (isRegisterMode && fullName.isBlank()) {
                                errorMessage = "Ingresa tu nombre completo para registrarte."
                                return@Button
                            }

                            isAuthenticating = true
                            errorMessage = null

                            scope.launch {
                                delay(800) // Simula validación y muestra estado visual deshabilitado
                                isAuthenticating = false
                                if (isRegisterMode) {
                                    snackbarHostState.showSnackbar("Cuenta registrada con éxito. Bienvenido.")
                                    onLoginSuccess(selectedRole)
                                } else {
                                    if ((inputUser == "L22280355@toluca.tecnm.mx" && inputPass == "123456") ||
                                        (inputUser == "admin@safeops.com" && inputPass == "123456") ||
                                        inputPass.length >= 6
                                    ) {
                                        onLoginSuccess(selectedRole)
                                    } else {
                                        errorMessage = "Credenciales inválidas. Verifica correo y contraseña."
                                    }
                                }
                            }
                        },
                        enabled = !isAuthenticating,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (isAuthenticating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.5.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("AUTENTICANDO...")
                        } else {
                            Text(
                                text = if (isRegisterMode) "REGISTRAR Y ENTRAR" else "INICIAR SESIÓN",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    TextButton(
                        onClick = {
                            isRegisterMode = !isRegisterMode
                            errorMessage = null
                        }
                    ) {
                        Text(
                            text = if (isRegisterMode) "¿Ya tienes cuenta? Inicia sesión" else "¿No tienes cuenta? Regístrate aquí",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}