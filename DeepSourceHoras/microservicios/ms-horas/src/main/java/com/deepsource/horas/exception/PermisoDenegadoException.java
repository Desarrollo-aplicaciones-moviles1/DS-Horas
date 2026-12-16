package com.deepsource.horas.exception;

import org.springframework.http.HttpStatus;

// Se lanza cuando el rol del usuario no tiene permiso para la acción pedida (responde 403)
public class PermisoDenegadoException extends ApiException {

    public PermisoDenegadoException(String rol, String accion) {
        super(HttpStatus.FORBIDDEN,
                "Tu rol (" + (rol == null || rol.isBlank() ? "sin rol" : rol) + ") no puede " + accion);
    }
}
