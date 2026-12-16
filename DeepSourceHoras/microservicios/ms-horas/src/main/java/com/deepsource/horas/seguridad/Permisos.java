package com.deepsource.horas.seguridad;

import com.deepsource.horas.exception.PermisoDenegadoException;
import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

// Qué puede hacer cada rol. La app manda el rol en el encabezado X-Rol y acá se valida,
// así que aunque alguien llame al endpoint directo, el permiso se respeta
public final class Permisos {

    public enum Accion {
        REGISTRAR_HORAS("registrar horas"),
        EDITAR_REGISTROS("editar registros"),
        ELIMINAR_REGISTROS("eliminar registros"),
        GESTIONAR_PROYECTOS("crear o finalizar proyectos"),
        ELIMINAR_PROYECTOS("eliminar proyectos");

        private final String descripcion;

        Accion(String descripcion) {
            this.descripcion = descripcion;
        }

        public String getDescripcion() {
            return descripcion;
        }
    }

    private static final Map<Accion, Set<String>> ROLES_PERMITIDOS = new EnumMap<>(Accion.class);

    static {
        ROLES_PERMITIDOS.put(Accion.REGISTRAR_HORAS, Set.of("ADMINISTRADOR", "JEFE_PROYECTO", "COLABORADOR"));
        ROLES_PERMITIDOS.put(Accion.EDITAR_REGISTROS, Set.of("ADMINISTRADOR", "JEFE_PROYECTO"));
        ROLES_PERMITIDOS.put(Accion.ELIMINAR_REGISTROS, Set.of("ADMINISTRADOR"));
        ROLES_PERMITIDOS.put(Accion.GESTIONAR_PROYECTOS, Set.of("ADMINISTRADOR", "JEFE_PROYECTO"));
        ROLES_PERMITIDOS.put(Accion.ELIMINAR_PROYECTOS, Set.of("ADMINISTRADOR"));
    }

    private Permisos() {
    }

    public static boolean permite(String rol, Accion accion) {
        return rol != null && ROLES_PERMITIDOS.get(accion).contains(rol.trim().toUpperCase());
    }

    // Lanza PermisoDenegadoException (403) si el rol no puede hacer la acción
    public static void exigir(String rol, Accion accion) {
        if (!permite(rol, accion)) {
            throw new PermisoDenegadoException(rol, accion.getDescripcion());
        }
    }
}
