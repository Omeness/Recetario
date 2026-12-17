package com.example.recetario

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class Catalogo : AppCompatActivity() {

    private val listaRecetas = mutableListOf<Receta>()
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

        recetaAdapter = RecetaAdapter(listaRecetas)
        rvRecetas.layoutManager = LinearLayoutManager(this)
        rvRecetas.adapter = recetaAdapter

        actualizarContador()
    }

    override fun onResume() {
        super.onResume()
        cargarRecetasDesdeFirestore()
    }

    private fun cargarRecetasDesdeFirestore() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid == null) {
            Toast.makeText(this, getString(R.string.msg_sesion_no_iniciada), Toast.LENGTH_LONG).show()
            val intent = Intent(this, Login::class.java)
            startActivity(intent)
            finish()
            return
        }

        val db = FirebaseFirestore.getInstance()
        db.collection("usuarios").document(uid).collection("recetas")
            .orderBy("nombre")
            .get()
            .addOnCompleteListener(this) { tarea ->
                if (tarea.isSuccessful) {
                    listaRecetas.clear()
                    val documentos = tarea.result
                    if (documentos != null) {
                        for (doc in documentos) {
                            val id = doc.id
                            val nombre = doc.getString("nombre") ?: ""
                            val dificultad = doc.getString("dificultad") ?: ""
                            val descripcion = doc.getString("descripcion") ?: ""
                            val categoria = doc.getString("categoria") ?: ""
                            val favorita = doc.getBoolean("favorita") ?: false

                            val ingredientesRaw = doc.get("ingredientes") as? List<*> ?: emptyList<Any>()
                            val ingredientes = ingredientesRaw.mapNotNull { item ->
                                val mapa = item as? Map<*, *> ?: return@mapNotNull null
                                val nombreIng = mapa["nombre"] as? String ?: return@mapNotNull null
                                val gramaje = (mapa["gramaje"] as? Number)?.toDouble() ?: 0.0
                                val porcentaje = (mapa["porcentaje"] as? Number)?.toDouble() ?: 0.0
                                Ingrediente(nombreIng, gramaje, porcentaje)
                            }

                            listaRecetas.add(
                                Receta(
                                    id = id,
                                    nombre = nombre,
                                    dificultad = dificultad,
                                    descripcion = descripcion,
                                    ingredientes = ingredientes,
                                    favorita = favorita,
                                    categoria = categoria
                                )
                            )
                        }
                    }
                    recetaAdapter.notifyDataSetChanged()
                    actualizarContador()
                } else {
                    Toast.makeText(
                        this,
                        getString(R.string.msg_error_cargar_recetas, tarea.exception?.message ?: ""),
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }

    private fun actualizarContador() {
        txtNumeroRegistros.text = listaRecetas.size.toString().padStart(3, '0')
    }

    fun tabAgregarOnClick(view: View) {
        val intent = Intent(this, Agregar::class.java)
        startActivity(intent)
    }

    fun tabChefOnClick(view: View) {
        val intent = Intent(this, IA::class.java)
        startActivity(intent)
    }

    fun tabVolverOnClick(view: View) {
        FirebaseAuth.getInstance().signOut()
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }
}
