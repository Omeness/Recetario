package com.example.recetario

// TODO: TEMPORAL EN MEMORIA - Eliminar o reemplazar por DAO/Room/Firebase cuando se integre la base de datos.
object RepositorioRecetas {

    // TODO: TEMPORAL EN MEMORIA - Lista inicial hardcodeada mientras no exista persistencia en BD.
    val recetas = mutableListOf(
        Receta(
            nombre = "Profiterol",
            dificultad = "Intermedia",
            descripcion = "Masa choux horneada rellena de crema",
            identificador = 1,
            ingredientes = listOf(
                Ingrediente("Harina", 80.0, 100.0),
                Ingrediente("Mantequilla", 60.0, 75.0),
                Ingrediente("Agua", 70.0, 87.5),
                Ingrediente("Leche", 70.0, 87.5),
                Ingrediente("Azúcar", 10.0, 12.5)
            ),
            favorita = true,
            categoria = "Dulce"
        ),
        Receta(
            nombre = "Kuchen Manzana",
            dificultad = "Principiante",
            descripcion = "Tarta clásica con manzanas y canela",
            identificador = 2,
            ingredientes = listOf(
                Ingrediente("Harina", 250.0, 100.0),
                Ingrediente("Mantequilla", 125.0, 50.0),
                Ingrediente("Azúcar", 100.0, 40.0),
                Ingrediente("Manzana", 300.0, 120.0),
                Ingrediente("Huevo", 55.0, 22.0)
            ),
            favorita = false,
            categoria = "Dulce"
        ),
        Receta(
            nombre = "Pizza Margarita",
            dificultad = "Principiante",
            descripcion = "Masa fermentada con tomate y albahaca",
            identificador = 3,
            ingredientes = listOf(
                Ingrediente("Harina 00", 500.0, 100.0),
                Ingrediente("Agua", 325.0, 65.0),
                Ingrediente("Sal", 10.0, 2.0),
                Ingrediente("Levadura fresca", 5.0, 1.0),
                Ingrediente("Aceite de oliva", 15.0, 3.0)
            ),
            favorita = false,
            categoria = "Salado"
        ),
        Receta(
            nombre = "Brownie",
            dificultad = "Intermedia",
            descripcion = "Bizcocho húmedo de chocolate oscuro",
            identificador = 4,
            ingredientes = listOf(
                Ingrediente("Harina", 120.0, 100.0),
                Ingrediente("Chocolate amargo", 200.0, 166.7),
                Ingrediente("Mantequilla", 150.0, 125.0),
                Ingrediente("Azúcar", 180.0, 150.0),
                Ingrediente("Huevo", 165.0, 137.5)
            ),
            favorita = false,
            categoria = "Dulce"
        ),
        Receta(
            nombre = "Muffins",
            dificultad = "Principiante",
            descripcion = "Muffins esponjosos de vainilla",
            identificador = 5,
            ingredientes = listOf(
                Ingrediente("Harina", 240.0, 100.0),
                Ingrediente("Azúcar", 140.0, 58.3),
                Ingrediente("Leche", 180.0, 75.0),
                Ingrediente("Aceite", 80.0, 33.3),
                Ingrediente("Polvo de hornear", 10.0, 4.2)
            ),
            favorita = false,
            categoria = "Dulce"
        ),
        Receta(
            nombre = "Clafouti",
            dificultad = "Intermedia",
            descripcion = "Postre francés horneado con cerezas",
            identificador = 6,
            ingredientes = listOf(
                Ingrediente("Harina", 90.0, 100.0),
                Ingrediente("Leche", 250.0, 277.8),
                Ingrediente("Azúcar", 80.0, 88.9),
                Ingrediente("Huevo", 165.0, 183.3),
                Ingrediente("Cerezas", 300.0, 333.3)
            ),
            favorita = false,
            categoria = "Dulce"
        ),
        Receta(
            nombre = "Croissant",
            dificultad = "Avanzado",
            descripcion = "Masa hojaldrada laminada con mantequilla",
            identificador = 7,
            ingredientes = listOf(
                Ingrediente("Harina fuerza", 500.0, 100.0),
                Ingrediente("Agua", 140.0, 28.0),
                Ingrediente("Leche", 130.0, 26.0),
                Ingrediente("Azúcar", 55.0, 11.0),
                Ingrediente("Mantequilla empaste", 250.0, 50.0),
                Ingrediente("Sal", 10.0, 2.0),
                Ingrediente("Levadura", 10.0, 2.0)
            ),
            favorita = false,
            categoria = "Dulce"
        )
    )

    // TODO: TEMPORAL EN MEMORIA - Reemplazar por operación INSERT en base de datos.
    fun agregarReceta(receta: Receta) {
        recetas.add(receta)
    }

    // TODO: TEMPORAL EN MEMORIA - Reemplazar por operación DELETE en base de datos.
    fun eliminarRecetaPorId(identificador: Int) {
        recetas.removeAll { it.identificador == identificador }
    }

    // TODO: TEMPORAL EN MEMORIA - Reemplazar por operación UPDATE de favorita en base de datos.
    fun actualizarFavorita(identificador: Int, favorita: Boolean) {
        recetas.find { it.identificador == identificador }?.favorita = favorita
    }

    // TODO: TEMPORAL EN MEMORIA - Reemplazar por consulta SELECT por ID en base de datos.
    fun obtenerPorId(identificador: Int): Receta? {
        return recetas.find { it.identificador == identificador }
    }

    // TODO: TEMPORAL EN MEMORIA - El ID autoincremental lo gestionará la base de datos.
    fun obtenerSiguienteId(): Int {
        return (recetas.maxOfOrNull { it.identificador } ?: 0) + 1
    }
}
