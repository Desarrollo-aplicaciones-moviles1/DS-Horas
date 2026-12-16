package com.example.deepsourcehoras.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.deepsourcehoras.di.Fabricas
import com.example.deepsourcehoras.model.CuentaUiState
import com.example.deepsourcehoras.ui.components.CampoTexto
import com.example.deepsourcehoras.ui.components.MensajeError
import com.example.deepsourcehoras.ui.theme.DeepSourceHorasTheme
import com.example.deepsourcehoras.ui.viewmodel.RegistroUsuarioViewModel

@Composable
fun RegistroUsuarioScreen(
    onBack: () -> Unit,
    viewModel: RegistroUsuarioViewModel = viewModel(factory = Fabricas.registroUsuario)
) {
    val state by viewModel.uiState.collectAsState()

    RegistroUsuarioScreen(
        state = state,
        onBack = onBack,
        onNombreChange = viewModel::onNombreChange,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onConfirmacionChange = viewModel::onConfirmacionChange,
        onRegistrarClick = viewModel::onRegistrarClick
    )
}

// Solo dibuja
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistroUsuarioScreen(
    state: CuentaUiState,
    onBack: () -> Unit,
    onNombreChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmacionChange: (String) -> Unit,
    onRegistrarClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Crear cuenta") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (state.completado) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(56.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(state.mensajeExito.orEmpty(), style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(24.dp))
                Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                    Text("Ir a iniciar sesión")
                }
            } else {
                Text(
                    text = "Tu cuenta nueva empieza con el rol Colaborador.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(16.dp))

                CampoTexto(
                    valor = state.nombre,
                    label = "Nombre completo",
                    error = state.errores.nombre,
                    onChange = onNombreChange,
                    icono = rememberVectorPainter(Icons.Filled.Person),
                    enabled = !state.cargando
                )
                CampoTexto(
                    valor = state.email,
                    label = "Correo electrónico",
                    error = state.errores.email,
                    onChange = onEmailChange,
                    icono = rememberVectorPainter(Icons.Filled.Email),
                    tipoTeclado = KeyboardType.Email,
                    enabled = !state.cargando
                )
                CampoTexto(
                    valor = state.password,
                    label = "Contraseña",
                    error = state.errores.password,
                    onChange = onPasswordChange,
                    icono = rememberVectorPainter(Icons.Filled.Lock),
                    esPassword = true,
                    enabled = !state.cargando
                )
                CampoTexto(
                    valor = state.confirmacion,
                    label = "Repite la contraseña",
                    error = state.errores.confirmacion,
                    onChange = onConfirmacionChange,
                    icono = rememberVectorPainter(Icons.Filled.Lock),
                    esPassword = true,
                    enabled = !state.cargando
                )

                state.mensajeError?.let {
                    MensajeError(texto = it, modifier = Modifier.padding(top = 8.dp))
                }

                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onRegistrarClick,
                    enabled = !state.cargando,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (state.cargando) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp))
                    } else {
                        Text("Crear cuenta")
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RegistroUsuarioScreenPreview() {
    DeepSourceHorasTheme {
        RegistroUsuarioScreen(
            state = CuentaUiState(),
            onBack = {},
            onNombreChange = {},
            onEmailChange = {},
            onPasswordChange = {},
            onConfirmacionChange = {},
            onRegistrarClick = {}
        )
    }
}
