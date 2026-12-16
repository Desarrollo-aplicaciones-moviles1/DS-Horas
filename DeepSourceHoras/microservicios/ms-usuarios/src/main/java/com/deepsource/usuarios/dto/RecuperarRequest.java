package com.deepsource.usuarios.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Recuperar contraseña: se indica el correo de la cuenta y la clave nueva
public record RecuperarRequest(
        @NotBlank(message = "El correo es obligatorio") @Email(message = "Correo no válido") String email,
        @NotBlank(message = "La contraseña nueva es obligatoria")
        @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres") String passwordNueva
) {
}
