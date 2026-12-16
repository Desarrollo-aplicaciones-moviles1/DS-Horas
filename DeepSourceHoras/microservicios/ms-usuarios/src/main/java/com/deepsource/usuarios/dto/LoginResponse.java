package com.deepsource.usuarios.dto;

import com.deepsource.usuarios.model.Rol;

public record LoginResponse(String token, Long id, String nombre, String email, Rol rol) {
}
