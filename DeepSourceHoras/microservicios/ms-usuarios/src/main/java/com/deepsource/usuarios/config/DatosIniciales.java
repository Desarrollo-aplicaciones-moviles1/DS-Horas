package com.deepsource.usuarios.config;

import com.deepsource.usuarios.model.Rol;
import com.deepsource.usuarios.model.Usuario;
import com.deepsource.usuarios.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// Cuentas de prueba del equipo, una por rol (todas con la clave 123456).
// El orden importa: ms-horas usa los id 1, 2 y 3 para repartir los registros de ejemplo
@Component
public class DatosIniciales implements CommandLineRunner {

    private record Cuenta(String nombre, String email, Rol rol) { }

    private static final Cuenta[] EQUIPO = {
            new Cuenta("Usuario", "usuario@deepsource.io", Rol.COLABORADOR),
            new Cuenta("Carla Muñoz", "carla@deepsource.io", Rol.JEFE_PROYECTO),
            new Cuenta("Diego Rojas", "diego@deepsource.io", Rol.ADMINISTRADOR),
            new Cuenta("Invitado", "invitado@deepsource.io", Rol.INVITADO)
    };

    private final UsuarioRepository repositorio;
    private final PasswordEncoder encoder;

    public DatosIniciales(UsuarioRepository repositorio, PasswordEncoder encoder) {
        this.repositorio = repositorio;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        for (Cuenta cuenta : EQUIPO) {
            var existente = repositorio.findByEmailIgnoreCase(cuenta.email());
            if (existente.isEmpty()) {
                repositorio.save(new Usuario(cuenta.nombre(), cuenta.email(),
                        encoder.encode("123456"), cuenta.rol()));
            } else if (existente.get().getRol() != cuenta.rol()) {
                // Cuentas creadas antes de que existieran los roles
                existente.get().setRol(cuenta.rol());
                repositorio.save(existente.get());
            }
        }
    }
}
