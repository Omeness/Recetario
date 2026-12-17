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
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class Detalle : AppCompatActivity() {

    private var recetaId: String = ""
    private var revirtiendoSwitch: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_detalle)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        recetaId = intent.getStringExtra("id") ?: ""
        val numeroLote = intent.getIntExtra("lote", 0)
        val nombre = intent.getStringExtra("nombre") ?: getString(R.string.receta_1_titulo)
        val dificultad = intent.getStringExtra("dificultad") ?: getString(R.string.dificultad_intermedio)
        val esFavorita = intent.getBooleanExtra("favorita", false)

        val ingredientesRecibidos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getSerializableExtra("ingredientes", ArrayList::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getSerializableExtra("ingredientes") as? ArrayList<*>
        }?.filterIsInstance<Ingrediente>() ?: emptyList()

        val loteTexto = if (numeroLote > 0) numeroLote.toString().padStart(3, '0') else "000"
        findViewById<TextView>(R.id.txtFichaDetalleBarra).text =
            getString(R.string.ficha_detalle_barra_formato, loteTexto)
        findViewById<TextView>(R.id.txtNombreDetalle).text = nombre
        findViewById<TextView>(R.id.txtNivelDetalle).text = dificultad

        val swFavorito = findViewById<Switch>(R.id.swFavoritoDetalle)
        swFavorito.isChecked = esFavorita
        swFavorito.setOnCheckedChangeListener { _, isChecked ->
            if (revirtiendoSwitch) return@setOnCheckedChangeListener

            val uid = FirebaseAuth.getInstance().currentUser?.uid
            if (uid == null || recetaId.isEmpty()) {
                revirtiendoSwitch = true
                swFavorito.isChecked = !isChecked
                revirtiendoSwitch = false
                Toast.makeText(this, getString(R.string.msg_sesion_no_iniciada), Toast.LENGTH_LONG).show()
                return@setOnCheckedChangeListener
            }

            swFavorito.isEnabled = false
            FirebaseFirestore.getInstance()
                .collection("usuarios")
                .document(uid)
                .collection("recetas")
                .document(recetaId)
                .update("favorita", isChecked)
                .addOnCompleteListener(this) { tarea ->
                    swFavorito.isEnabled = true
                    if (!tarea.isSuccessful) {
                        revirtiendoSwitch = true
                        swFavorito.isChecked = !isChecked
                        revirtiendoSwitch = false
                        Toast.makeText(
                            this,
                            getString(R.string.msg_error_actualizar_favorita, tarea.exception?.message ?: ""),
                            Toast.LENGTH_LONG
                        ).show()
                    }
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
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid == null || recetaId.isEmpty()) {
            Toast.makeText(this, getString(R.string.msg_sesion_no_iniciada), Toast.LENGTH_LONG).show()
            return
        }

        view.isEnabled = false
        FirebaseFirestore.getInstance()
            .collection("usuarios")
            .document(uid)
            .collection("recetas")
            .document(recetaId)
            .delete()
            .addOnCompleteListener(this) { tarea ->
                if (tarea.isSuccessful) {
                    Toast.makeText(this, getString(R.string.msg_receta_eliminada), Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    view.isEnabled = true
                    Toast.makeText(
                        this,
                        getString(R.string.msg_error_eliminar_receta, tarea.exception?.message ?: ""),
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }
}
