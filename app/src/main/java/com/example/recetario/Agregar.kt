package com.example.recetario

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class Agregar : AppCompatActivity() {

    private val listaIngredientes = mutableListOf<Ingrediente>()
    private lateinit var ingredienteAdapter: IngredienteRecetaAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_agregar)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val edtIngrediente = findViewById<EditText>(R.id.edtIngrediente)
        val edtGramaje = findViewById<EditText>(R.id.edtGramaje)
        val edtPorcentaje = findViewById<EditText>(R.id.edtPorcentaje)
        val btnAgregarIngrediente = findViewById<ImageButton>(R.id.btnAgregarIngrediente)
        val rvIngredientes = findViewById<RecyclerView>(R.id.rvIngredientesAgregar)

        ingredienteAdapter = IngredienteRecetaAdapter(listaIngredientes) { position ->
            listaIngredientes.removeAt(position)
            ingredienteAdapter.notifyItemRemoved(position)
            ingredienteAdapter.notifyItemRangeChanged(position, listaIngredientes.size)
        }

        rvIngredientes.layoutManager = LinearLayoutManager(this)
        rvIngredientes.adapter = ingredienteAdapter

        btnAgregarIngrediente.setOnClickListener {
            val nombre = edtIngrediente.text.toString().trim()
            val gramajeTexto = edtGramaje.text.toString().trim().replace(',', '.')
            val porcentajeTexto = edtPorcentaje.text.toString().trim().replace(',', '.')

            if (nombre.isEmpty()) {
                edtIngrediente.error = "Ingresa un ingrediente"
                edtIngrediente.requestFocus()
                return@setOnClickListener
            }

            val gramaje = gramajeTexto.toDoubleOrNull()
            if (gramaje == null || gramaje <= 0.0) {
                edtGramaje.error = "Peso inválido"
                edtGramaje.requestFocus()
                return@setOnClickListener
            }

            val porcentaje = porcentajeTexto.toDoubleOrNull()
            if (porcentaje == null || porcentaje <= 0.0) {
                edtPorcentaje.error = "% inválido"
                edtPorcentaje.requestFocus()
                return@setOnClickListener
            }

            listaIngredientes.add(Ingrediente(nombre, gramaje, porcentaje))
            ingredienteAdapter.notifyItemInserted(listaIngredientes.size - 1)

            edtIngrediente.text.clear()
            edtGramaje.text.clear()
            edtPorcentaje.text.clear()
            edtIngrediente.requestFocus()
        }
    }

    fun tabVolverOnClick(view: View) {
        finish()
    }

    fun btnCancelarOnClick(view: View) {
        val intent = Intent(this, Catalogo::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        startActivity(intent)
        finish()
    }

    fun tabVolverACatalogo(view: View) {
        val intent = Intent(this, Catalogo::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        startActivity(intent)
        finish()
    }

    fun btnAgregarReceta(view: View) {
        val edtNombreReceta = findViewById<EditText>(R.id.edtNombreReceta)
        val edtDescripcion = findViewById<EditText>(R.id.edtDescripcion)
        val spnCategoria = findViewById<Spinner>(R.id.spnCategoria)
        val rgDificultad = findViewById<RadioGroup>(R.id.rgDificultad)

        val nombre = edtNombreReceta.text.toString().trim()
        val descripcion = edtDescripcion.text.toString().trim()
        val categoria = spnCategoria.selectedItem?.toString() ?: ""

        if (nombre.isEmpty()) {
            edtNombreReceta.error = "Ingresa el nombre de la receta"
            edtNombreReceta.requestFocus()
            return
        }

        val rbSeleccionado = findViewById<RadioButton>(rgDificultad.checkedRadioButtonId)
        val dificultad = rbSeleccionado?.text?.toString()?.trim()
            ?: getString(R.string.dificultad_principiante)

        // TODO: TEMPORAL EN MEMORIA - Reemplazar por INSERT en la base de datos cuando se integre persistencia.
        val nuevaReceta = Receta(
            nombre = nombre,
            dificultad = dificultad,
            detalle = descripcion.ifEmpty { categoria },
            identificador = RepositorioRecetas.obtenerSiguienteId(),
            ingredientes = listaIngredientes.toList(),
            favorita = false,
            categoria = categoria
        )
        RepositorioRecetas.agregarReceta(nuevaReceta)

        Toast.makeText(this, "Receta agregada", Toast.LENGTH_LONG).show()
        finish()
    }
}
