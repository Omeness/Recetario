package com.example.recetario

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class Catalogo : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_catalogo)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val recetas = listOf(
            Receta("Profiterol", "Intermedia", "Descripcion generica Profiterol", 1),
            Receta("Kuchen Manzana", "Principiante", "Descripcion generica Kuchen Manzana", 2),
            Receta("Pizza Margarita", "Principiante", "Descripcion generica Pizza Margarita", 3),
            Receta("Brownie", "Intermedia", "Descripcion generica Brownie", 4),
            Receta("Muffins", "Principiante", "Descripcion generica Muffins", 5),
            Receta("Clafouti", "Intermedia", "Descripcion generica Clafouti", 6),
            Receta("Crosan", "Avanzado", "Descripcion generica Crosan", 7),

        )

        val rvRecetas = findViewById<RecyclerView>(R.id.rvRecetas)
        rvRecetas.layoutManager = LinearLayoutManager(this)
        rvRecetas.adapter = RecetaAdapter(recetas)


    }
    fun tabAgregarOnClick(view: View) {
        val intent = Intent(this, Agregar::class.java)
        startActivity(intent)
    }
    fun tabVolverOnClick(view: View) {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }
    fun detalleOnClick(view: View) {
        val intent = Intent(this, Detalle::class.java)
        startActivity(intent)
    }
    fun btnFavoritoOnClick(view: View) {
        Toast.makeText(this,"Se agrego a favoritos!", Toast.LENGTH_LONG).show()
    }
}
