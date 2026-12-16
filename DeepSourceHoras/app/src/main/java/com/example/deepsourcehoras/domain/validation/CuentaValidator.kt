package com.example.deepsourcehoras.domain.validation

import com.example.deepsourcehoras.model.CuentaErrores

// Reglas de los formularios de cuenta: registro, recuperar contraseña y perfil.
// No usa clases de Android, así se puede probar por separado
object CuentaValidator {

    const val MIN_PASSWORD = 6
    const val MIN_NOMBRE = 2
    const val MAX_NOMBRE = 60

    fun registro(nombre: String, email: String, password: String, confirmacion: String) = CuentaErrores(
        nombre = errorNombre(nombre),
        email = errorEmail(email),
        password = errorPassword(password),
        confirmacion = errorConfirmacion(password, confirmacion)
    )

    fun recuperar(email: String, passwordNueva: String, confirmacion: String) = CuentaErrores(
        email = errorEmail(email),
        password = errorPassword(passwordNueva),
        confirmacion = errorConfirmacion(passwordNueva, confirmacion)
    )

    // En el perfil la contraseña es opcional: solo se valida si el usuario escribió una nueva
    fun perfil(nombre: String, email: String, passwordNueva: String, confirmacion: String): CuentaErrores {
        val cambiaClave = passwordNueva.isNotEmpty()
        return CuentaErrores(
            nombre = errorNombre(nombre),
            email = errorEmail(email),
            password = if (cambiaClave) errorPassword(passwordNueva) else null,
            confirmacion = if (cambiaClave) errorConfirmacion(passwordNueva, confirmacion) else null
        )
    }

    private fun errorNombre(nombre: String): String? {
        val limpio = nombre.trim()
        return when {
            limpio.isEmpty() -> "Ingresa tu nombre"
            limpio.length < MIN_NOMBRE -> "Mínimo $MIN_NOMBRE caracteres"
            limpio.length > MAX_NOMBRE -> "Máximo $MAX_NOMBRE caracteres"
            else -> null
        }
    }

    private fun errorEmail(email: String): String? {
        val correo = email.trim()
        return when {
            correo.isEmpty() -> "Ingresa tu correo"
            !LoginValidator.formatoCorreo.matches(correo) -> "Correo no válido"
            else -> null
        }
    }

    private fun errorPassword(password: String): String? = when {
        password.isBlank() -> "Ingresa una contraseña"
        password.length < MIN_PASSWORD -> "Mínimo $MIN_PASSWORD caracteres"
        else -> null
    }

    private fun errorConfirmacion(password: String, confirmacion: String): String? = when {
        confirmacion.isEmpty() -> "Repite la contraseña"
        confirmacion != password -> "Las contraseñas no coinciden"
        else -> null
    }
}
