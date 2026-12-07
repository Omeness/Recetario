package com.example.recetario

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class Detalle : AppCompatActivity() {

    private var recetaId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_detalle)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        recetaId = intent.getIntExtra("identificador", -1)
        val nombre = intent.getStringExtra("nombre") ?: getString(R.string.receta_1_titulo)
        val dificultad = intent.getStringExtra("dificultad") ?: getString(R.string.dificultad_intermedio)

        // TODO: TEMPORAL EN MEMORIA - Leer el estado de favorita desde la base de datos por ID.
        val esFavorita = RepositorioRecetas.obtenerPorId(recetaId)?.favorita
            ?: intent.getBooleanExtra("favorita", false)

        val ingredientesRecibidos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getSerializableExtra("ingredientes", ArrayList::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getSerializableExtra("ingredientes") as? ArrayList<*>
        }?.filterIsInstance<Ingrediente>() ?: emptyList()

        val loteTexto = if (recetaId > 0) recetaId.toString().padStart(3, '0') else "000"
        findViewById<TextView>(R.id.txtFichaDetalleBarra).text =
            getString(R.string.ficha_detalle_barra_formato, loteTexto)
        findViewById<TextView>(R.id.txtNombreDetalle).text = nombre
        findViewById<TextView>(R.id.txtNivelDetalle).text = dificultad

        val swFavorito = findViewById<Switch>(R.id.swFavoritoDetalle)
        swFavorito.isChecked = esFavorita
        swFavorito.setOnCheckedChangeListener { _, isChecked ->
            // TODO: TEMPORAL EN MEMORIA - Reemplazar por UPDATE de favorita en la base de datos.
            if (recetaId != -1) {
                RepositorioRecetas.actualizarFavorita(recetaId, isChecked)
            }
        }

        val rvIngredientes = findViewById<RecyclerView>(R.id.rvIngredientesDetalle)
        rvIngredientes.layoutManager = LinearLayoutManager(this)
        rvIngredientes.adapter = IngredienteRecetaAdapter(ingredientesRecibidos)
    }

    fun tabVolverOnClick(view: View) {
        val intent = Intent(this, Catalogo::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        startActivity(intent)
        finish()
    }

    fun btnEliminarDetalle(view: View) {
        // TODO: TEMPORAL EN MEMORIA - Reemplazar por DELETE en la base de datos.
        if (recetaId != -1) {
            RepositorioRecetas.eliminarRecetaPorId(recetaId)
        }
        Toast.makeText(this, "Se elimino de tus recetas.", Toast.LENGTH_LONG).show()
        finish()
    }
}
