package com.example.pruebaanuncios1

data class Tarea(
    val nombre: String,
    val fecha: String,
    val hora: String,
    var isCompleted: Boolean = false // <--- Nueva variable
)