package com.example.deepsourcehoras.domain.roles

// Se lanza cuando el rol del usuario no tiene permiso para lo que intentó hacer
class PermisoDenegadoException(val accion: String, val rol: String) :
    Exception("Tu rol ($rol) no puede $accion")
