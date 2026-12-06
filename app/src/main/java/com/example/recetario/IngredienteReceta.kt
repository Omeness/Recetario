package com.example.recetario

import java.io.Serializable

data class Ingrediente(
    val nombre: String,
    var gramaje: Double,
    var porcentaje: Double
) : Serializable

data class DetalleReceta(
    val ingredientes: List<Ingrediente>
) : Serializable
