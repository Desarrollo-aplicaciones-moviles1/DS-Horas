package com.example.deepsourcehoras.data.remote

import com.example.deepsourcehoras.data.remote.dto.LoginRequestDto
import com.example.deepsourcehoras.data.remote.dto.LoginResponseDto
import com.example.deepsourcehoras.data.remote.dto.MensajeDto
import com.example.deepsourcehoras.data.remote.dto.PerfilRequestDto
import com.example.deepsourcehoras.data.remote.dto.RecuperarRequestDto
import com.example.deepsourcehoras.data.remote.dto.RegistroUsuarioRequestDto
import com.example.deepsourcehoras.data.remote.dto.UsuarioDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// Microservicio ms-usuarios (puerto 8081)
interface UsuariosApi {
    @POST("api/auth/login")
    suspend fun login(@Body datos: LoginRequestDto): LoginResponseDto

    // Registro de una cuenta nueva (queda con rol colaborador)
    @POST("api/usuarios")
    suspend fun registrar(@Body datos: RegistroUsuarioRequestDto): UsuarioDto

    @POST("api/auth/recuperar")
    suspend fun recuperar(@Body datos: RecuperarRequestDto): MensajeDto

    @GET("api/usuarios/{id}")
    suspend fun usuario(@Path("id") id: Long): UsuarioDto

    @PUT("api/usuarios/{id}/perfil")
    suspend fun actualizarPerfil(@Path("id") id: Long, @Body datos: PerfilRequestDto): UsuarioDto
}
