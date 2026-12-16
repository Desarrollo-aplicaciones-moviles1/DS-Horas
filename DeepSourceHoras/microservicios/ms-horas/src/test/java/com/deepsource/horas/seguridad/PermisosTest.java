package com.deepsource.horas.seguridad;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.deepsource.horas.exception.PermisoDenegadoException;
import com.deepsource.horas.seguridad.Permisos.Accion;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

// Qué puede hacer cada uno de los 4 roles
class PermisosTest {

    @Test
    void cadaRolSoloPuedeLoQueLeCorresponde() {
        // Administrador: todo
        for (Accion accion : Accion.values()) {
            assertThat(Permisos.permite("ADMINISTRADOR", accion)).isTrue();
        }
        // Jefe de proyecto: registra, edita registros y gestiona proyectos, pero no elimina
        assertThat(Permisos.permite("JEFE_PROYECTO", Accion.EDITAR_REGISTROS)).isTrue();
        assertThat(Permisos.permite("JEFE_PROYECTO", Accion.GESTIONAR_PROYECTOS)).isTrue();
        assertThat(Permisos.permite("JEFE_PROYECTO", Accion.ELIMINAR_REGISTROS)).isFalse();
        // Colaborador: solo registra horas
        assertThat(Permisos.permite("COLABORADOR", Accion.REGISTRAR_HORAS)).isTrue();
        assertThat(Permisos.permite("COLABORADOR", Accion.EDITAR_REGISTROS)).isFalse();
        // Invitado: solo consulta
        for (Accion accion : Accion.values()) {
            assertThat(Permisos.permite("INVITADO", accion)).isFalse();
        }
    }

    @Test
    void sinRolOConRolDesconocidoSeRechaza() {
        assertThat(Permisos.permite(null, Accion.REGISTRAR_HORAS)).isFalse();
        assertThat(Permisos.permite("HACKER", Accion.REGISTRAR_HORAS)).isFalse();
    }

    @Test
    void exigirLanzaPermisoDenegadoConCodigo403() {
        assertThatThrownBy(() -> Permisos.exigir("INVITADO", Accion.ELIMINAR_REGISTROS))
                .isInstanceOf(PermisoDenegadoException.class)
                .hasMessageContaining("INVITADO")
                .satisfies(e -> assertThat(((PermisoDenegadoException) e).getStatus()).isEqualTo(HttpStatus.FORBIDDEN));
    }
}
