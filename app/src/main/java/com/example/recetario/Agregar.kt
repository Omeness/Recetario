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
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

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
            val ingredienteValidado = validarCamposIngrediente(
                edtIngrediente,
                edtGramaje,
                edtPorcentaje
            ) ?: return@setOnClickListener

            listaIngredientes.add(ingredienteValidado)
            ingredienteAdapter.notifyItemInserted(listaIngredientes.size - 1)

            edtIngrediente.text.clear()
            edtGramaje.text.clear()
            edtPorcentaje.text.clear()
            edtIngrediente.error = null
            edtGramaje.error = null
            edtPorcentaje.error = null
            edtIngrediente.requestFocus()
        }
    }

    private fun validarCamposIngrediente(
        edtIngrediente: EditText,
        edtGramaje: EditText,
        edtPorcentaje: EditText
    ): Ingrediente? {
        val nombre = edtIngrediente.text.toString().trim()
        val gramajeTexto = edtGramaje.text.toString().trim().replace(',', '.')
        val porcentajeTexto = edtPorcentaje.text.toString().trim().replace(',', '.')

        if (nombre.isEmpty()) {
            edtIngrediente.error = getString(R.string.error_ingrediente_nombre)
            edtIngrediente.requestFocus()
            return null
        }

        val gramaje = gramajeTexto.toDoubleOrNull()
        if (gramajeTexto.isEmpty()) {
            edtGramaje.error = getString(R.string.error_ingrediente_peso_vacio)
            edtGramaje.requestFocus()
            return null
        }
        if (gramaje == null || gramaje <= 0.0) {
            edtGramaje.error = getString(R.string.error_ingrediente_peso_invalido)
            edtGramaje.requestFocus()
            return null
        }

        val porcentaje = porcentajeTexto.toDoubleOrNull()
        if (porcentajeTexto.isEmpty()) {
            edtPorcentaje.error = getString(R.string.error_ingrediente_porcentaje_vacio)
            edtPorcentaje.requestFocus()
            return null
        }
        if (porcentaje == null || porcentaje <= 0.0) {
            edtPorcentaje.error = getString(R.string.error_ingrediente_porcentaje_invalido)
            edtPorcentaje.requestFocus()
            return null
        }

        return Ingrediente(nombre, gramaje, porcentaje)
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

    fun tabChefOnClick(view: View) {
        val intent = Intent(this, IA::class.java)
        startActivity(intent)
    }

    fun btnAgregarReceta(view: View) {
        val edtNombreReceta = findViewById<EditText>(R.id.edtNombreReceta)
        val edtDescripcion = findViewById<EditText>(R.id.edtDescripcion)
        val spnCategoria = findViewById<Spinner>(R.id.spnCategoria)
        val rgDificultad = findViewById<RadioGroup>(R.id.rgDificultad)
        val edtIngrediente = findViewById<EditText>(R.id.edtIngrediente)
        val edtGramaje = findViewById<EditText>(R.id.edtGramaje)
        val edtPorcentaje = findViewById<EditText>(R.id.edtPorcentaje)

        val nombre = edtNombreReceta.text.toString().trim()
        val descripcion = edtDescripcion.text.toString().trim()
        val categoria = spnCategoria.selectedItem?.toString() ?: ""

        if (nombre.isEmpty()) {
            edtNombreReceta.error = getString(R.string.error_nombre_receta)
            edtNombreReceta.requestFocus()
            return
        }

        if (descripcion.isEmpty()) {
            edtDescripcion.error = getString(R.string.error_descripcion_receta)
            edtDescripcion.requestFocus()
            return
        }

        val hayTextoEnCamposIngrediente = edtIngrediente.text.isNotBlank() ||
            edtGramaje.text.isNotBlank() ||
            edtPorcentaje.text.isNotBlank()

        if (listaIngredientes.isEmpty()) {
            if (hayTextoEnCamposIngrediente) {
                val pendiente = validarCamposIngrediente(edtIngrediente, edtGramaje, edtPorcentaje)
                if (pendiente != null) {
                    Toast.makeText(this, getString(R.string.error_ingrediente_pendiente), Toast.LENGTH_LONG).show()
                }
            } else {
                edtIngrediente.error = getString(R.string.error_ingrediente_nombre)
                edtIngrediente.requestFocus()
                Toast.makeText(this, getString(R.string.error_receta_sin_ingredientes), Toast.LENGTH_LONG).show()
            }
            return
        }

        if (hayTextoEnCamposIngrediente) {
            val pendiente = validarCamposIngrediente(edtIngrediente, edtGramaje, edtPorcentaje)
            if (pendiente != null) {
                Toast.makeText(this, getString(R.string.error_ingrediente_pendiente), Toast.LENGTH_LONG).show()
            }
            return
        }

        val tieneIngredienteInvalido = listaIngredientes.any {
            it.nombre.isBlank() || it.gramaje <= 0.0 || it.porcentaje <= 0.0
        }
        if (tieneIngredienteInvalido) {
            Toast.makeText(this, getString(R.string.error_ingrediente_datos_incompletos), Toast.LENGTH_LONG).show()
            return
        }

        val rbSeleccionado = findViewById<RadioButton>(rgDificultad.checkedRadioButtonId)
        val dificultad = rbSeleccionado?.text?.toString()?.trim()
            ?: getString(R.string.dificultad_principiante)

        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid == null) {
            Toast.makeText(this, getString(R.string.msg_sesion_no_iniciada), Toast.LENGTH_LONG).show()
            return
        }

        val ingredientesMap = listaIngredientes.map { ingrediente ->
            hashMapOf(
                "nombre" to ingrediente.nombre,
                "gramaje" to ingrediente.gramaje,
                "porcentaje" to ingrediente.porcentaje
            )
        }

        val datos = hashMapOf(
            "nombre" to nombre,
            "descripcion" to descripcion,
            "categoria" to categoria,
            "dificultad" to dificultad,
            "favorita" to false,
            "ingredientes" to ingredientesMap
        )

        view.isEnabled = false
        val db = FirebaseFirestore.getInstance()
        db.collection("usuarios").document(uid).collection("recetas")
            .add(datos)
            .addOnCompleteListener(this) { entregado ->
                if (entregado.isSuccessful) {
                    Toast.makeText(this, getString(R.string.msg_receta_guardada), Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    view.isEnabled = true
                    Toast.makeText(
                        this,
                        getString(R.string.msg_error_guardar_receta, entregado.exception?.message ?: ""),
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }
}
