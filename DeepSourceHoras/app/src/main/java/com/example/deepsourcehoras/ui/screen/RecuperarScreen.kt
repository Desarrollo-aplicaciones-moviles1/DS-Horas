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
import com.example.deepsourcehoras.ui.viewmodel.RecuperarViewModel

@Composable
fun RecuperarScreen(
    onBack: () -> Unit,
    viewModel: RecuperarViewModel = viewModel(factory = Fabricas.recuperar)
) {
    val state by viewModel.uiState.collectAsState()

    RecuperarScreen(
        state = state,
        onBack = onBack,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onConfirmacionChange = viewModel::onConfirmacionChange,
        onRecuperarClick = viewModel::onRecuperarClick
    )
}

// Solo dibuja
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecuperarScreen(
    state: CuentaUiState,
    onBack: () -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmacionChange: (String) -> Unit,
    onRecuperarClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Recuperar contraseña") },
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
                    Text("Volver a iniciar sesión")
                }
            } else {
                Text(
                    text = "Indica el correo de tu cuenta y elige una contraseña nueva.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(16.dp))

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
                    onClick = onRecuperarClick,
                    enabled = !state.cargando,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (state.cargando) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp))
                    } else {
                        Text("Cambiar contraseña")
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RecuperarScreenPreview() {
    DeepSourceHorasTheme {
        RecuperarScreen(
            state = CuentaUiState(),
            onBack = {},
            onEmailChange = {},
            onPasswordChange = {},
            onConfirmacionChange = {},
            onRecuperarClick = {}
        )
    }
}
