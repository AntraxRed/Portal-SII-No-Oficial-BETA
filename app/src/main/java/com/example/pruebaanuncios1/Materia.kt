package com.example.pruebaanuncios1

data class Materia(
    val nombre: String,
    val profesor: String,
    val promedio: String,
    val periodo: String,          // Nuevo: Ej. "Enero - Abril 2026"
    val unidades: List<String>    // Nuevo: Lista de notas ["9.5", "10", "NA"]
)