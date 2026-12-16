package com.example.deepsourcehoras.model

// Errores por campo de los formularios de cuenta (registro, recuperar contraseña y perfil)
data class CuentaErrores(
    val nombre: String? = null,
    val email: String? = null,
    val password: String? = null,
    val confirmacion: String? = null
) {
    val hayErrores: Boolean
        get() = nombre != null || email != null || password != null || confirmacion != null
}

// Estado común de los tres formularios de cuenta
data class CuentaUiState(
    val nombre: String = "",
    val email: String = "",
    val password: String = "",
    val confirmacion: String = "",
    val errores: CuentaErrores = CuentaErrores(),
    val cargando: Boolean = false,
    val mensajeError: String? = null,
    // Registro y recuperar: si no es null el formulario terminó bien. En el perfil se muestra y se borra
    val mensajeExito: String? = null,
    // Solo se usa en el perfil
    val rolEtiqueta: String = ""
) {
    val completado: Boolean get() = mensajeExito != null
}
