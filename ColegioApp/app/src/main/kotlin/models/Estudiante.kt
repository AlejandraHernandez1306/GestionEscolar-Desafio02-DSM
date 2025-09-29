package com.example.colegioapp.models

data class Estudiante(
    val id: String = "",           // ID único asignado por Firebase
    val nombre: String = "",       // Nombre completo del estudiante
    val edad: Int = 0,             // Edad del estudiante
    val direccion: String = "",    // Dirección del estudiante
    val telefono: String = ""      // Teléfono del estudiante
)