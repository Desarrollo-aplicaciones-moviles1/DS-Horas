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
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import com.example.deepsourcehoras.ui.viewmodel.PerfilViewModel

@Composable
fun PerfilScreen(
    onBack: () -> Unit,
    viewModel: PerfilViewModel = viewModel(factory = Fabricas.perfil)
) {
    val state by viewModel.uiState.collectAsState()

    PerfilScreen(
        state = state,
        onBack = onBack,
        onNombreChange = viewModel::onNombreChange,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onConfirmacionChange = viewModel::onConfirmacionChange,
        onGuardarClick = viewModel::onGuardarClick,
        onMensajeMostrado = viewModel::onMensajeMostrado
    )
}

// Solo dibuja
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilScreen(
    state: CuentaUiState,
    onBack: () -> Unit,
    onNombreChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmacionChange: (String) -> Unit,
    onGuardarClick: () -> Unit,
    onMensajeMostrado: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(state.mensajeExito) {
        state.mensajeExito?.let {
            snackbarHostState.showSnackbar(it)
            onMensajeMostrado()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mi perfil") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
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
            if (state.cargando) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp))
            }
            if (state.rolEtiqueta.isNotEmpty()) {
                Text(
                    text = "Rol: ${state.rolEtiqueta}",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                )
            }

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

            Text(
                text = "Cambiar contraseña (opcional)",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 4.dp)
            )
            CampoTexto(
                valor = state.password,
                label = "Contraseña nueva",
                error = state.errores.password,
                onChange = onPasswordChange,
                icono = rememberVectorPainter(Icons.Filled.Lock),
                esPassword = true,
                enabled = !state.cargando
            )
            CampoTexto(
                valor = state.confirmacion,
                label = "Repite la contraseña nueva",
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
                onClick = onGuardarClick,
                enabled = !state.cargando,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (state.cargando) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp))
                } else {
                    Text("Guardar cambios")
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PerfilScreenPreview() {
    DeepSourceHorasTheme {
        PerfilScreen(
            state = CuentaUiState(nombre = "Carla Muñoz", email = "carla@deepsource.io", rolEtiqueta = "Jefe de proyecto"),
            onBack = {},
            onNombreChange = {},
            onEmailChange = {},
            onPasswordChange = {},
            onConfirmacionChange = {},
            onGuardarClick = {},
            onMensajeMostrado = {}
        )
    }
}
