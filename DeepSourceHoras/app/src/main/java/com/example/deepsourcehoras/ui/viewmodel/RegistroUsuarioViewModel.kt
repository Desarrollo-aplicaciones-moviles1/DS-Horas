package com.example.deepsourcehoras.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.deepsourcehoras.data.remote.ErroresRed
import com.example.deepsourcehoras.data.repository.AuthRepository
import com.example.deepsourcehoras.domain.validation.CuentaValidator
import com.example.deepsourcehoras.model.CuentaUiState
import com.example.deepsourcehoras.recursos.RecursosDispositivo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Pantalla "Crear cuenta": la cuenta nueva queda con rol colaborador
class RegistroUsuarioViewModel(
    private val repository: AuthRepository,
    private val recursos: RecursosDispositivo
) : ViewModel() {

    private val _uiState = MutableStateFlow(CuentaUiState())
    val uiState: StateFlow<CuentaUiState> = _uiState.asStateFlow()

    fun onNombreChange(valor: String) = _uiState.update {
        it.copy(nombre = valor, errores = it.errores.copy(nombre = null), mensajeError = null)
    }

    fun onEmailChange(valor: String) = _uiState.update {
        it.copy(email = valor, errores = it.errores.copy(email = null), mensajeError = null)
    }

    fun onPasswordChange(valor: String) = _uiState.update {
        it.copy(password = valor, errores = it.errores.copy(password = null), mensajeError = null)
    }

    fun onConfirmacionChange(valor: String) = _uiState.update {
        it.copy(confirmacion = valor, errores = it.errores.copy(confirmacion = null), mensajeError = null)
    }

    fun onRegistrarClick() {
        val estado = _uiState.value
        if (estado.cargando) return

        val errores = CuentaValidator.registro(estado.nombre, estado.email, estado.password, estado.confirmacion)
        _uiState.update { it.copy(errores = errores) }
        if (errores.hayErrores) {
            recursos.vibrarError()
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, mensajeError = null) }
            repository.registrar(estado.nombre.trim(), estado.email.trim(), estado.password)
                .onSuccess {
                    recursos.vibrarExito()
                    _uiState.update {
                        it.copy(cargando = false, mensajeExito = "Cuenta creada. Ya puedes iniciar sesión")
                    }
                }
                .onFailure { e ->
                    recursos.vibrarError()
                    _uiState.update { it.copy(cargando = false, mensajeError = ErroresRed.mensaje(e)) }
                }
        }
    }
}
