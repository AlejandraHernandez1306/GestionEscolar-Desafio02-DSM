package com.example.colegioapp.models
data class Nota(
    val id: String = "",           // ID único asignado por Firebase
    val estudianteId: String = "", // ID del estudiante al que pertenece la nota
    val grado: String = "",        // Grado del estudiante ("Primero", "Segundo", etc)
    val materia: String = "",      // Materia ("Matemáticas", "Ciencias", etc)
    val notaFinal: Double = 0.0    // Nota final (entre 0 y 10)
)