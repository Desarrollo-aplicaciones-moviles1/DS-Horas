package com.deepsource.horas.controller;

import com.deepsource.horas.dto.MinutosDiaResponse;
import com.deepsource.horas.dto.RegistroRequest;
import com.deepsource.horas.dto.RegistroResponse;
import com.deepsource.horas.seguridad.Permisos;
import com.deepsource.horas.seguridad.Permisos.Accion;
import com.deepsource.horas.service.RegistroService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// CRUD de registros de horas: /api/registros
@RestController
@RequestMapping("/api/registros")
public class RegistroController {

    // Encabezado con el rol del usuario (lo manda la app en cada petición)
    private static final String ROL = "X-Rol";

    private final RegistroService servicio;

    public RegistroController(RegistroService servicio) {
        this.servicio = servicio;
    }

    // GET /api/registros?limite=5
    @GetMapping
    public List<RegistroResponse> listar(@RequestParam(required = false) Integer limite) {
        return servicio.listar(limite);
    }

    // GET /api/registros/minutos-dia?fecha=2026-11-19
    @GetMapping("/minutos-dia")
    public MinutosDiaResponse minutosDelDia(@RequestParam String fecha) {
        return servicio.minutosDelDia(fecha);
    }

    @GetMapping("/{id}")
    public RegistroResponse obtener(@PathVariable Long id) {
        return servicio.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RegistroResponse crear(@RequestHeader(value = ROL, required = false) String rol,
                                  @Valid @RequestBody RegistroRequest datos) {
        Permisos.exigir(rol, Accion.REGISTRAR_HORAS);
        return servicio.crear(datos);
    }

    @PutMapping("/{id}")
    public RegistroResponse actualizar(@RequestHeader(value = ROL, required = false) String rol,
                                       @PathVariable Long id, @Valid @RequestBody RegistroRequest datos) {
        Permisos.exigir(rol, Accion.EDITAR_REGISTROS);
        return servicio.actualizar(id, datos);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@RequestHeader(value = ROL, required = false) String rol, @PathVariable Long id) {
        Permisos.exigir(rol, Accion.ELIMINAR_REGISTROS);
        servicio.eliminar(id);
    }
}
