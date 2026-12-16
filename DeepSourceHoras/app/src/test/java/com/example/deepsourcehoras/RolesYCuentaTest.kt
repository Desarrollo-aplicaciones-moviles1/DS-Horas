package com.example.deepsourcehoras

import com.example.deepsourcehoras.data.local.AporteEntidad
import com.example.deepsourcehoras.data.remote.ErroresRed
import com.example.deepsourcehoras.data.remote.UsuariosApi
import com.example.deepsourcehoras.data.remote.dto.LoginResponseDto
import com.example.deepsourcehoras.data.remote.dto.MensajeDto
import com.example.deepsourcehoras.data.remote.dto.UsuarioDto
import com.example.deepsourcehoras.data.repository.AuthRepository
import com.example.deepsourcehoras.data.repository.HorasRepository
import com.example.deepsourcehoras.domain.roles.Administrador
import com.example.deepsourcehoras.domain.roles.Colaborador
import com.example.deepsourcehoras.domain.roles.Invitado
import com.example.deepsourcehoras.domain.roles.JefeProyecto
import com.example.deepsourcehoras.domain.roles.PermisoDenegadoException
import com.example.deepsourcehoras.domain.roles.Rol
import com.example.deepsourcehoras.domain.validation.CuentaValidator
import com.example.deepsourcehoras.model.LoginResult
import com.example.deepsourcehoras.recursos.RecursosDispositivo
import com.example.deepsourcehoras.ui.viewmodel.HistorialViewModel
import com.example.deepsourcehoras.ui.viewmodel.HomeViewModel
import com.example.deepsourcehoras.ui.viewmodel.LoginViewModel
import com.example.deepsourcehoras.ui.viewmodel.MisProyectosViewModel
import com.example.deepsourcehoras.ui.viewmodel.PerfilViewModel
import com.example.deepsourcehoras.ui.viewmodel.RecuperarViewModel
import com.example.deepsourcehoras.ui.viewmodel.RegistroUsuarioViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import java.io.IOException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test

// Pruebas de los roles (herencia y polimorfismo), las validaciones de cuenta,
// los ViewModel de registro, recuperar contraseña y perfil, y los permisos por rol

class RolesTest {

    @Test
    fun `cada rol hereda los permisos del anterior y suma los suyos`() {
        val invitado: Rol = Invitado()
        val colaborador: Rol = Colaborador()
        val jefe: Rol = JefeProyecto()
        val admin: Rol = Administrador()

        // Invitado: solo consulta
        assertFalse(invitado.puedeRegistrarHoras())
        assertFalse(invitado.puedeEditarRegistros())
        assertFalse(invitado.puedeEliminarRegistros())
        assertFalse(invitado.puedeGestionarProyectos())
        // Colaborador: registra horas
        assertTrue(colaborador.puedeRegistrarHoras())
        assertFalse(colaborador.puedeEditarRegistros())
        // Jefe de proyecto: lo del colaborador + editar y gestionar proyectos
        assertTrue(jefe.puedeRegistrarHoras())
        assertTrue(jefe.puedeEditarRegistros())
        assertTrue(jefe.puedeGestionarProyectos())
        assertFalse(jefe.puedeEliminarRegistros())
        // Administrador: todo
        assertTrue(admin.puedeEliminarRegistros())
        assertTrue(admin.puedeGestionarProyectos())
    }

    @Test
    fun `la jerarquia de clases es la esperada`() {
        val admin: Rol = Administrador()
        val jefe: Rol = JefeProyecto()
        val invitado: Rol = Invitado()
        assertTrue(admin is JefeProyecto)
        assertTrue(jefe is Colaborador)
        assertFalse(invitado is Colaborador)
    }

    @Test
    fun `polimorfismo - la misma pregunta da respuestas distintas segun el rol`() {
        val roles: List<Rol> = listOf(Invitado(), Colaborador(), JefeProyecto(), Administrador())
        assertEquals(listOf(false, false, true, true), roles.map { it.puedeEditarRegistros() })
        assertEquals(listOf(false, false, false, true), roles.map { it.puedeEliminarRegistros() })
    }

    @Test
    fun `desde convierte el texto del servidor en el rol correcto`() {
        assertEquals("ADMINISTRADOR", Rol.desde("ADMINISTRADOR").codigo)
        assertEquals("JEFE_PROYECTO", Rol.desde("jefe_proyecto").codigo)
        assertEquals("INVITADO", Rol.desde(" INVITADO ").codigo)
        // Vacío o desconocido: colaborador, igual que el servidor
        assertEquals("COLABORADOR", Rol.desde(null).codigo)
        assertEquals("COLABORADOR", Rol.desde("otra cosa").codigo)
        assertEquals("Jefe de proyecto", Rol.desde("JEFE_PROYECTO").etiqueta)
    }

    @Test
    fun `exigir lanza PermisoDenegadoException si el rol no puede`() {
        try {
            Invitado().exigirEliminarRegistros()
            fail("Debía lanzar PermisoDenegadoException")
        } catch (e: PermisoDenegadoException) {
            assertEquals("Tu rol (Invitado) no puede eliminar registros", e.message)
        }
        // Si tiene el permiso no pasa nada
        Administrador().exigirEliminarRegistros()
        JefeProyecto().exigirEditarRegistros()
        Colaborador().exigirRegistrarHoras()
        JefeProyecto().exigirGestionarProyectos()
    }
}

class CuentaValidatorTest {

    @Test
    fun `registro valida nombre, correo, contrasena y confirmacion`() {
        val vacio = CuentaValidator.registro("", "", "", "")
        assertEquals("Ingresa tu nombre", vacio.nombre)
        assertEquals("Ingresa tu correo", vacio.email)
        assertEquals("Ingresa una contraseña", vacio.password)
        assertEquals("Repite la contraseña", vacio.confirmacion)
        assertTrue(vacio.hayErrores)

        val malo = CuentaValidator.registro("A", "correo", "123", "124")
        assertEquals("Mínimo 2 caracteres", malo.nombre)
        assertEquals("Correo no válido", malo.email)
        assertEquals("Mínimo 6 caracteres", malo.password)
        assertEquals("Las contraseñas no coinciden", malo.confirmacion)

        assertEquals("Máximo 60 caracteres", CuentaValidator.registro("a".repeat(61), "a@b.cl", "123456", "123456").nombre)
        assertFalse(CuentaValidator.registro("Ana Pérez", "ana@b.cl", "123456", "123456").hayErrores)
    }

    @Test
    fun `recuperar pide correo y contrasena nueva confirmada`() {
        assertFalse(CuentaValidator.recuperar("a@b.cl", "nueva123", "nueva123").hayErrores)
        val errores = CuentaValidator.recuperar("a@b", "1", "2")
        assertEquals("Correo no válido", errores.email)
        assertEquals("Mínimo 6 caracteres", errores.password)
        assertNull(errores.nombre)
    }

    @Test
    fun `en el perfil la contrasena es opcional`() {
        // Sin contraseña nueva solo se validan nombre y correo
        assertFalse(CuentaValidator.perfil("Ana", "a@b.cl", "", "").hayErrores)
        // Con contraseña nueva se valida ella y su confirmación
        val errores = CuentaValidator.perfil("Ana", "a@b.cl", "123", "")
        assertEquals("Mínimo 6 caracteres", errores.password)
        assertEquals("Repite la contraseña", errores.confirmacion)
        assertEquals("Ingresa tu nombre", CuentaValidator.perfil(" ", "a@b.cl", "", "").nombre)
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class AuthRepositoryCuentaTest {

    private val api = mockk<UsuariosApi>()
    private val auth = AuthRepository(api, UnconfinedTestDispatcher())

    @Test
    fun `el login devuelve el rol del usuario`() = runTest {
        coEvery { api.login(any()) } returns LoginResponseDto("tok", 2, "Carla", "c@d.io", "JEFE_PROYECTO")
        assertEquals(LoginResult.Success("tok", "Carla", 2, "JEFE_PROYECTO"), auth.loginUser("c@d.io", "123456"))

        // Servidor sin rol: colaborador
        coEvery { api.login(any()) } returns LoginResponseDto("tok", 1, "Usuario", "u@d.io")
        assertEquals("COLABORADOR", (auth.loginUser("u@d.io", "123456") as LoginResult.Success).rol)
    }

    @Test
    fun `registrar, recuperar y perfil usan los endpoints de ms-usuarios`() = runTest {
        coEvery { api.registrar(any()) } returns UsuarioDto(9, "Ana", "ana@d.io", "COLABORADOR")
        assertEquals(9L, auth.registrar("Ana", "ana@d.io", "123456").getOrThrow().id)

        coEvery { api.recuperar(any()) } returns MensajeDto("Contraseña actualizada")
        assertEquals("Contraseña actualizada", auth.recuperar("ana@d.io", "nueva123").getOrThrow())
        coEvery { api.recuperar(any()) } returns MensajeDto(null)
        assertEquals("Contraseña actualizada", auth.recuperar("ana@d.io", "nueva123").getOrThrow())

        coEvery { api.usuario(9) } returns UsuarioDto(9, "Ana", "ana@d.io", "INVITADO")
        assertEquals("INVITADO", auth.obtenerPerfil(9).getOrThrow().rol)

        coEvery { api.actualizarPerfil(9, any()) } returns UsuarioDto(9, "Ana Díaz", "ana@d.io", "INVITADO")
        assertEquals("Ana Díaz", auth.actualizarPerfil(9, "Ana Díaz", "ana@d.io", null).getOrThrow().nombre)
    }

    @Test
    fun `los errores del servidor se convierten en Result de falla`() = runTest {
        coEvery { api.registrar(any()) } throws errorHttp(409, """{"mensaje":"Ya existe un usuario con ese correo"}""")
        val repetido = auth.registrar("Ana", "ana@d.io", "123456")
        assertTrue(repetido.isFailure)
        assertEquals("Ya existe un usuario con ese correo", ErroresRed.mensaje(repetido.exceptionOrNull()!!))

        coEvery { api.recuperar(any()) } throws IOException()
        assertEquals(ErroresRed.SIN_CONEXION, ErroresRed.mensaje(auth.recuperar("a@d.io", "123456").exceptionOrNull()!!))
    }
}

class LoginGuardaRolTest {
    @get:Rule val main = MainDispatcherRule()

    @Test
    fun `al iniciar sesion se guarda el rol`() {
        val auth = mockk<AuthRepository>()
        val sesion = SesionFalsa()
        val recursos = mockk<RecursosDispositivo>(relaxed = true)
        val vm = LoginViewModel(auth, sesion, recursos)

        coEvery { auth.loginUser("c@d.io", "123456") } returns LoginResult.Success("tok", "Carla", 2, "JEFE_PROYECTO")
        vm.onEmailChange("c@d.io")
        vm.onPasswordChange("123456")
        vm.onLoginClick {}
        assertEquals("JEFE_PROYECTO", sesion.rolGuardado)
        assertEquals("Jefe de proyecto", sesion.rol().etiqueta)
    }
}

class RegistroUsuarioViewModelTest {
    @get:Rule val main = MainDispatcherRule()

    private val auth = mockk<AuthRepository>()
    private val recursos = mockk<RecursosDispositivo>(relaxed = true)
    private val vm = RegistroUsuarioViewModel(auth, recursos)

    private fun llenar(nombre: String = "Ana Pérez", email: String = "ana@d.io", clave: String = "123456", repite: String = "123456") {
        vm.onNombreChange(nombre)
        vm.onEmailChange(email)
        vm.onPasswordChange(clave)
        vm.onConfirmacionChange(repite)
    }

    @Test
    fun `no llama al servidor si hay errores`() {
        vm.onRegistrarClick()
        assertTrue(vm.uiState.value.errores.hayErrores)
        coVerify(exactly = 0) { auth.registrar(any(), any(), any()) }
        verify { recursos.vibrarError() }

        llenar(repite = "otra")
        vm.onRegistrarClick()
        assertEquals("Las contraseñas no coinciden", vm.uiState.value.errores.confirmacion)
        coVerify(exactly = 0) { auth.registrar(any(), any(), any()) }
    }

    @Test
    fun `crea la cuenta y muestra el exito`() {
        coEvery { auth.registrar("Ana Pérez", "ana@d.io", "123456") } returns Result.success(UsuarioDto(9, "Ana Pérez", "ana@d.io", "COLABORADOR"))
        llenar(nombre = " Ana Pérez ", email = " ana@d.io ")
        // Al escribir en un campo se limpia su error
        assertNull(vm.uiState.value.errores.nombre)
        vm.onRegistrarClick()
        val estado = vm.uiState.value
        assertTrue(estado.completado)
        assertFalse(estado.cargando)
        verify { recursos.vibrarExito() }
    }

    @Test
    fun `muestra el error del servidor si el correo ya existe`() {
        coEvery { auth.registrar(any(), any(), any()) } returns Result.failure(errorHttp(409, """{"mensaje":"Ya existe un usuario con ese correo"}"""))
        llenar()
        vm.onRegistrarClick()
        assertEquals("Ya existe un usuario con ese correo", vm.uiState.value.mensajeError)
        assertFalse(vm.uiState.value.completado)
        verify { recursos.vibrarError() }
    }
}

class RecuperarViewModelTest {
    @get:Rule val main = MainDispatcherRule()

    private val auth = mockk<AuthRepository>()
    private val recursos = mockk<RecursosDispositivo>(relaxed = true)
    private val vm = RecuperarViewModel(auth, recursos)

    @Test
    fun `valida y cambia la contrasena`() {
        vm.onRecuperarClick()
        assertTrue(vm.uiState.value.errores.hayErrores)
        coVerify(exactly = 0) { auth.recuperar(any(), any()) }

        coEvery { auth.recuperar("ana@d.io", "nueva123") } returns Result.success("Contraseña actualizada")
        vm.onEmailChange(" ana@d.io ")
        vm.onPasswordChange("nueva123")
        vm.onConfirmacionChange("nueva123")
        vm.onRecuperarClick()
        assertTrue(vm.uiState.value.completado)
        assertEquals("Contraseña actualizada", vm.uiState.value.mensajeExito)
    }

    @Test
    fun `avisa si la cuenta no existe o no hay conexion`() {
        coEvery { auth.recuperar(any(), any()) } returns Result.failure(errorHttp(404, """{"mensaje":"No existe una cuenta con ese correo"}"""))
        vm.onEmailChange("nadie@d.io")
        vm.onPasswordChange("nueva123")
        vm.onConfirmacionChange("nueva123")
        vm.onRecuperarClick()
        assertEquals("No existe una cuenta con ese correo", vm.uiState.value.mensajeError)

        coEvery { auth.recuperar(any(), any()) } returns Result.failure(IOException())
        vm.onRecuperarClick()
        assertEquals(ErroresRed.SIN_CONEXION, vm.uiState.value.mensajeError)
        assertFalse(vm.uiState.value.completado)
    }
}

class PerfilViewModelTest {
    @get:Rule val main = MainDispatcherRule()

    private val auth = mockk<AuthRepository>()
    private val recursos = mockk<RecursosDispositivo>(relaxed = true)
    private val sesion = SesionFalsa("tok", "Carla", 7).also { it.guardarRol("JEFE_PROYECTO") }

    @Test
    fun `carga el perfil desde el servidor`() {
        coEvery { auth.obtenerPerfil(7) } returns Result.success(UsuarioDto(7, "Carla Muñoz", "carla@d.io", "JEFE_PROYECTO"))
        val vm = PerfilViewModel(auth, sesion, recursos)
        val estado = vm.uiState.value
        assertEquals("Carla Muñoz", estado.nombre)
        assertEquals("carla@d.io", estado.email)
        assertEquals("Jefe de proyecto", estado.rolEtiqueta)
        assertFalse(estado.cargando)
    }

    @Test
    fun `guarda los cambios y actualiza el nombre de la sesion`() {
        coEvery { auth.obtenerPerfil(7) } returns Result.success(UsuarioDto(7, "Carla Muñoz", "carla@d.io", "JEFE_PROYECTO"))
        coEvery { auth.actualizarPerfil(7, "Carla M.", "carla@d.io", null) } returns
            Result.success(UsuarioDto(7, "Carla M.", "carla@d.io", "JEFE_PROYECTO"))
        val vm = PerfilViewModel(auth, sesion, recursos)

        vm.onNombreChange("Carla M.")
        vm.onGuardarClick()
        assertEquals("Perfil actualizado", vm.uiState.value.mensajeExito)
        assertEquals("Carla M.", sesion.usuario())
        vm.onMensajeMostrado()
        assertNull(vm.uiState.value.mensajeExito)
    }

    @Test
    fun `cambia la contrasena solo si se escribe una nueva y coincide`() {
        coEvery { auth.obtenerPerfil(7) } returns Result.success(UsuarioDto(7, "Carla", "carla@d.io", "JEFE_PROYECTO"))
        coEvery { auth.actualizarPerfil(7, "Carla", "carla@d.io", "nueva123") } returns
            Result.success(UsuarioDto(7, "Carla", "carla@d.io", "JEFE_PROYECTO"))
        val vm = PerfilViewModel(auth, sesion, recursos)

        vm.onPasswordChange("nueva123")
        vm.onConfirmacionChange("distinta")
        vm.onGuardarClick()
        assertEquals("Las contraseñas no coinciden", vm.uiState.value.errores.confirmacion)
        coVerify(exactly = 0) { auth.actualizarPerfil(any(), any(), any(), any()) }

        vm.onConfirmacionChange("nueva123")
        vm.onGuardarClick()
        coVerify { auth.actualizarPerfil(7, "Carla", "carla@d.io", "nueva123") }
        assertEquals("", vm.uiState.value.password)
    }

    @Test
    fun `muestra el error del servidor y falla sin sesion`() {
        coEvery { auth.obtenerPerfil(7) } returns Result.failure(IOException())
        val vm = PerfilViewModel(auth, sesion, recursos)
        assertEquals(ErroresRed.SIN_CONEXION, vm.uiState.value.mensajeError)

        coEvery { auth.actualizarPerfil(any(), any(), any(), any()) } returns
            Result.failure(errorHttp(409, """{"mensaje":"Ya existe un usuario con ese correo"}"""))
        vm.onNombreChange("Carla")
        vm.onEmailChange("otra@d.io")
        vm.onGuardarClick()
        assertEquals("Ya existe un usuario con ese correo", vm.uiState.value.mensajeError)

        val sinSesion = PerfilViewModel(auth, SesionFalsa(), recursos)
        sinSesion.onGuardarClick()
        assertNotNull(sinSesion.uiState.value.mensajeError)
    }
}

class PermisosPorRolTest {
    @get:Rule val main = MainDispatcherRule()

    private val repo = mockk<HorasRepository>()
    private val recursos = mockk<RecursosDispositivo>(relaxed = true)

    private fun historial(rol: Rol): HistorialViewModel {
        every { repo.observarRegistros(null) } returns flowOf(listOf(registro(1)))
        coEvery { repo.sincronizar() } returns Result.success(Unit)
        return HistorialViewModel(repo, recursos) { rol }
    }

    private fun proyectos(rol: Rol): MisProyectosViewModel {
        every { repo.observarProyectos() } returns flowOf(listOf(proyecto(1, "Web")))
        every { repo.observarAportes() } returns flowOf(listOf(AporteEntidad(1, 1, "Usuario", 60)))
        return MisProyectosViewModel(repo, recursos, { rol }) { 1L }
    }

    @Test
    fun `el historial muestra los botones segun el rol`() {
        assertEquals(false to false, historial(Invitado()).uiState.value.let { it.puedeEditar to it.puedeEliminar })
        assertEquals(false to false, historial(Colaborador()).uiState.value.let { it.puedeEditar to it.puedeEliminar })
        assertEquals(true to false, historial(JefeProyecto()).uiState.value.let { it.puedeEditar to it.puedeEliminar })
        assertEquals(true to true, historial(Administrador()).uiState.value.let { it.puedeEditar to it.puedeEliminar })
    }

    @Test
    fun `un colaborador no puede editar ni eliminar registros`() {
        val vm = historial(Colaborador())
        var abrio = false
        vm.onEditarClick(1) { abrio = true }
        assertFalse(abrio)
        assertEquals("Tu rol (Colaborador) no puede editar registros", vm.uiState.value.mensaje)

        vm.onMensajeMostrado()
        vm.onEliminarClick(vm.uiState.value.registros[0])
        assertNull(vm.uiState.value.porEliminar)
        assertEquals("Tu rol (Colaborador) no puede eliminar registros", vm.uiState.value.mensaje)
        verify { recursos.vibrarError() }
    }

    @Test
    fun `un jefe de proyecto puede editar pero no eliminar`() {
        val vm = historial(JefeProyecto())
        var idAbierto = 0L
        vm.onEditarClick(1) { idAbierto = it }
        assertEquals(1L, idAbierto)

        vm.onEliminarClick(vm.uiState.value.registros[0])
        assertNull(vm.uiState.value.porEliminar)
        assertNotNull(vm.uiState.value.mensaje)
    }

    @Test
    fun `solo jefe de proyecto y administrador gestionan proyectos`() {
        assertFalse(proyectos(Invitado()).uiState.value.puedeGestionar)
        assertFalse(proyectos(Colaborador()).uiState.value.puedeGestionar)
        assertTrue(proyectos(JefeProyecto()).uiState.value.puedeGestionar)

        val colaborador = proyectos(Colaborador())
        colaborador.onNuevoClick()
        assertFalse(colaborador.uiState.value.dialogoNuevo)
        assertEquals("Tu rol (Colaborador) no puede crear o finalizar proyectos", colaborador.uiState.value.mensaje)
        colaborador.onFinalizarClick(colaborador.uiState.value.proyectos[0])
        assertNull(colaborador.uiState.value.porFinalizar)

        val jefe = proyectos(JefeProyecto())
        jefe.onNuevoClick()
        assertTrue(jefe.uiState.value.dialogoNuevo)
        jefe.onFinalizarClick(jefe.uiState.value.proyectos[0])
        assertNotNull(jefe.uiState.value.porFinalizar)
    }

    @Test
    fun `el inicio muestra el rol y bloquea registrar horas al invitado`() {
        every { repo.observarProyectos() } returns flowOf(emptyList())
        every { repo.observarRegistros(5) } returns flowOf(emptyList())
        coEvery { repo.sincronizar() } returns Result.success(Unit)

        val invitado = SesionFalsa("tok", "Invitado", 4).also { it.guardarRol("INVITADO") }
        val vmInvitado = HomeViewModel(repo, invitado)
        assertEquals("Invitado", vmInvitado.uiState.value.rolEtiqueta)
        assertFalse(vmInvitado.uiState.value.puedeRegistrar)

        val jefa = SesionFalsa("tok", "Carla", 2).also { it.guardarRol("JEFE_PROYECTO") }
        val vmJefa = HomeViewModel(repo, jefa)
        assertTrue(vmJefa.uiState.value.puedeRegistrar)

        // Al volver del perfil se refresca el nombre
        jefa.actualizarNombre("Carla M.")
        vmJefa.refrescarSesion()
        assertEquals("Carla M.", vmJefa.uiState.value.userName)
    }
}
