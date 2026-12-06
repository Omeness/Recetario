package com.example.recetario

import java.io.Serializable

data class Receta(
    val nombre: String,
    val dificultad: String,
    val detalle: String,
    val identificador: Int,
    val ingredientes: List<Ingrediente> = emptyList(),
    var favorita: Boolean = false,
    val categoria: String = ""
) : Serializable
