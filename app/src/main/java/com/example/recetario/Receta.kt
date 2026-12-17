package com.example.recetario

import java.io.Serializable

data class Receta(
    val id: String = "",
    val nombre: String = "",
    val dificultad: String = "",
    val descripcion: String = "",
    val identificador: Int = 0,
    val ingredientes: List<Ingrediente> = emptyList(),
    var favorita: Boolean = false,
    val categoria: String = ""
) : Serializable
