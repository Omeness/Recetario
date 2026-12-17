package com.example.recetario

import java.io.Serializable

data class Ingrediente(
    val nombre: String = "",
    var gramaje: Double = 0.0,
    var porcentaje: Double = 0.0
) : Serializable

data class DetalleReceta(
    val ingredientes: List<Ingrediente>
) : Serializable
