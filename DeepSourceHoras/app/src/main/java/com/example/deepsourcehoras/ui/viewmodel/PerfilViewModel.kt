package com.example.deepsourcehoras.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.deepsourcehoras.data.preferences.SesionStore
import com.example.deepsourcehoras.data.remote.ErroresRed
import com.example.deepsourcehoras.data.repository.AuthRepository
import com.example.deepsourcehoras.domain.roles.Rol
import com.example.deepsourcehoras.domain.validation.CuentaValidator
import com.example.deepsourcehoras.model.CuentaUiState
import com.example.deepsourcehoras.recursos.RecursosDispositivo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Pantalla "Mi perfil": nombre, correo y (opcional) contraseña nueva
class PerfilViewModel(
    private val repository: AuthRepository,
    private val sesion: SesionStore,
    private val recursos: RecursosDispositivo
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        CuentaUiState(nombre = sesion.usuario() ?: "", rolEtiqueta = sesion.rol().etiqueta)
    )
    val uiState: StateFlow<CuentaUiState> = _uiState.asStateFlow()

    init {
        cargarPerfil()
    }

    // Trae nombre, correo y rol desde ms-usuarios
    private fun cargarPerfil() {
        val id = sesion.usuarioId() ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true) }
            repository.obtenerPerfil(id)
                .onSuccess { usuario ->
                    _uiState.update {
                        it.copy(
                            nombre = usuario.nombre,
                            email = usuario.email,
                            rolEtiqueta = Rol.desde(usuario.rol).etiqueta,
                            cargando = false
                        )
                    }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(cargando = false, mensajeError = ErroresRed.mensaje(e)) }
                }
        }
    }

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

    fun onGuardarClick() {
        val estado = _uiState.value
        if (estado.cargando) return
        val id = sesion.usuarioId() ?: run {
            _uiState.update { it.copy(mensajeError = "No hay una sesión iniciada") }
            return
        }

        val errores = CuentaValidator.perfil(estado.nombre, estado.email, estado.password, estado.confirmacion)
        _uiState.update { it.copy(errores = errores) }
        if (errores.hayErrores) {
            recursos.vibrarError()
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, mensajeError = null) }
            repository.actualizarPerfil(
                id = id,
                nombre = estado.nombre.trim(),
                email = estado.email.trim(),
                passwordNueva = estado.password.ifEmpty { null }
            )
                .onSuccess { usuario ->
                    sesion.actualizarNombre(usuario.nombre)
                    recursos.vibrarExito()
                    _uiState.update {
                        it.copy(
                            nombre = usuario.nombre,
                            email = usuario.email,
                            password = "",
                            confirmacion = "",
                            cargando = false,
                            mensajeExito = "Perfil actualizado"
                        )
                    }
                }
                .onFailure { e ->
                    recursos.vibrarError()
                    _uiState.update { it.copy(cargando = false, mensajeError = ErroresRed.mensaje(e)) }
                }
        }
    }

    fun onMensajeMostrado() {
        _uiState.update { it.copy(mensajeExito = null) }
    }
}
