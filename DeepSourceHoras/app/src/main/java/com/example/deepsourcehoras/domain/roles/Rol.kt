package com.example.deepsourcehoras.domain.roles

// Roles de la app. Rol es la clase base: por defecto no permite nada y cada rol hereda
// lo del anterior y le suma permisos (herencia). Las pantallas y los ViewModel solo preguntan
// "puedeX()" sin saber qué rol es (polimorfismo).
//
//   Rol (base, sin permisos)
//    ├─ Invitado          solo consulta
//    └─ Colaborador       + registrar horas
//        └─ JefeProyecto  + editar registros y crear/finalizar proyectos
//            └─ Administrador  + eliminar registros
abstract class Rol(val codigo: String, val etiqueta: String) {

    open fun puedeRegistrarHoras(): Boolean = false
    open fun puedeEditarRegistros(): Boolean = false
    open fun puedeEliminarRegistros(): Boolean = false
    open fun puedeGestionarProyectos(): Boolean = false

    // Versiones que lanzan PermisoDenegadoException si el rol no tiene el permiso
    fun exigirRegistrarHoras() = exigir(puedeRegistrarHoras(), "registrar horas")
    fun exigirEditarRegistros() = exigir(puedeEditarRegistros(), "editar registros")
    fun exigirEliminarRegistros() = exigir(puedeEliminarRegistros(), "eliminar registros")
    fun exigirGestionarProyectos() = exigir(puedeGestionarProyectos(), "crear o finalizar proyectos")

    private fun exigir(permitido: Boolean, accion: String) {
        if (!permitido) throw PermisoDenegadoException(accion, etiqueta)
    }

    companion object {
        // El servidor manda el rol como texto (ADMINISTRADOR, JEFE_PROYECTO, ...).
        // Si viene vacío o desconocido se usa el rol por defecto: colaborador
        fun desde(codigo: String?): Rol = when (codigo?.trim()?.uppercase()) {
            "ADMINISTRADOR" -> Administrador()
            "JEFE_PROYECTO" -> JefeProyecto()
            "INVITADO" -> Invitado()
            else -> Colaborador()
        }
    }
}

class Invitado : Rol("INVITADO", "Invitado")

open class Colaborador(codigo: String = "COLABORADOR", etiqueta: String = "Colaborador") : Rol(codigo, etiqueta) {
    override fun puedeRegistrarHoras() = true
}

open class JefeProyecto(codigo: String = "JEFE_PROYECTO", etiqueta: String = "Jefe de proyecto") :
    Colaborador(codigo, etiqueta) {
    override fun puedeEditarRegistros() = true
    override fun puedeGestionarProyectos() = true
}

class Administrador : JefeProyecto("ADMINISTRADOR", "Administrador") {
    override fun puedeEliminarRegistros() = true
}
