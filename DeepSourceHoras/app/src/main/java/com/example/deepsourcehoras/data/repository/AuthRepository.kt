package com.example.deepsourcehoras.data.repository

import com.example.deepsourcehoras.data.remote.ErroresRed
import com.example.deepsourcehoras.data.remote.UsuariosApi
import com.example.deepsourcehoras.data.remote.dto.LoginRequestDto
import com.example.deepsourcehoras.data.remote.dto.PerfilRequestDto
import com.example.deepsourcehoras.data.remote.dto.RecuperarRequestDto
import com.example.deepsourcehoras.data.remote.dto.RegistroUsuarioRequestDto
import com.example.deepsourcehoras.data.remote.dto.UsuarioDto
import com.example.deepsourcehoras.model.LoginResult
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException

// Login, registro, recuperar contraseña y perfil contra el microservicio ms-usuarios
class AuthRepository(
    private val api: UsuariosApi,
    private val io: CoroutineDispatcher = Dispatchers.IO
) {

    suspend fun loginUser(email: String, password: String): LoginResult =
        withContext(io) {
            try {
                val respuesta = api.login(LoginRequestDto(email, password))
                LoginResult.Success(
                    respuesta.token,
                    respuesta.nombre,
                    respuesta.id,
                    respuesta.rol ?: "COLABORADOR"
                )
            } catch (e: HttpException) {
                if (e.code() == 401) LoginResult.Error("Correo o contraseña incorrectos")
                else LoginResult.Error(ErroresRed.mensaje(e))
            } catch (e: IOException) {
                LoginResult.Error(ErroresRed.mensaje(e))
            }
        }

    suspend fun registrar(nombre: String, email: String, password: String): Result<UsuarioDto> =
        ejecutar { api.registrar(RegistroUsuarioRequestDto(nombre, email, password)) }

    // Devuelve el mensaje de confirmación del servidor
    suspend fun recuperar(email: String, passwordNueva: String): Result<String> =
        ejecutar { api.recuperar(RecuperarRequestDto(email, passwordNueva)).mensaje ?: "Contraseña actualizada" }

    suspend fun obtenerPerfil(id: Long): Result<UsuarioDto> =
        ejecutar { api.usuario(id) }

    suspend fun actualizarPerfil(id: Long, nombre: String, email: String, passwordNueva: String?): Result<UsuarioDto> =
        ejecutar { api.actualizarPerfil(id, PerfilRequestDto(nombre, email, passwordNueva)) }

    // Corre en segundo plano y convierte las excepciones en Result
    private suspend fun <T> ejecutar(bloque: suspend () -> T): Result<T> =
        withContext(io) {
            try {
                Result.success(bloque())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
}
