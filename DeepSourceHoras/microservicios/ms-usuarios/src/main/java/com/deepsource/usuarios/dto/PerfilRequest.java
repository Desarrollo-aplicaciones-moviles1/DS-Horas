package com.deepsource.usuarios.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Editar perfil: nombre y correo. La contraseña es opcional (null = no se cambia)
public record PerfilRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 2, max = 60, message = "El nombre debe tener entre 2 y 60 caracteres") String nombre,
        @NotBlank(message = "El correo es obligatorio") @Email(message = "Correo no válido") String email,
        @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres") String passwordNueva
) {
}
