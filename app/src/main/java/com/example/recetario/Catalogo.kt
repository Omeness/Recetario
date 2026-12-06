package com.example.recetario

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class Catalogo : AppCompatActivity() {

    private lateinit var recetaAdapter: RecetaAdapter
    private lateinit var txtNumeroRegistros: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_catalogo)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        txtNumeroRegistros = findViewById(R.id.txtNumeroRegistrosCatalogo)
        val rvRecetas = findViewById<RecyclerView>(R.id.rvRecetas)

        // TODO: TEMPORAL EN MEMORIA - Reemplazar RepositorioRecetas.recetas por datos cargados desde la base de datos.
        recetaAdapter = RecetaAdapter(RepositorioRecetas.recetas)
        rvRecetas.layoutManager = LinearLayoutManager(this)
        rvRecetas.adapter = recetaAdapter

        actualizarContador()
    }

    override fun onResume() {
        super.onResume()
        // TODO: TEMPORAL EN MEMORIA - Al volver de Agregar o Detalle, recargar la lista desde la base de datos.
        recetaAdapter.notifyDataSetChanged()
        actualizarContador()
    }

    private fun actualizarContador() {
        txtNumeroRegistros.text = RepositorioRecetas.recetas.size.toString().padStart(3, '0')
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
}
