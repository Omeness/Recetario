package com.example.recetario

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class IA : AppCompatActivity() {

    private lateinit var edtRespuesta: EditText
    private lateinit var btnGenerar: Button
    private lateinit var txtRespuesta: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_ia)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        edtRespuesta = findViewById(R.id.edtRespuesta)
        btnGenerar = findViewById(R.id.btnGenerar)
        txtRespuesta = findViewById(R.id.txtRespuesta)

        btnGenerar.setOnClickListener {
            val peticion = edtRespuesta.text.toString().trim()
            if (peticion.isEmpty()) {
                edtRespuesta.error = getString(R.string.ia_error_campo_vacio)
                edtRespuesta.requestFocus()
                return@setOnClickListener
            }

            val uid = FirebaseAuth.getInstance().currentUser?.uid
            if (uid == null) {
                txtRespuesta.text = getString(R.string.msg_sesion_no_iniciada)
                return@setOnClickListener
            }

            btnGenerar.isEnabled = false
            txtRespuesta.text = getString(R.string.ia_espera)
            leerRecetasYConsultar(uid, peticion)
        }
    }

    private fun leerRecetasYConsultar(uid: String, peticion: String) {
        val db = FirebaseFirestore.getInstance()
        db.collection("usuarios").document(uid).collection("recetas")
            .orderBy("nombre")
            .get()
            .addOnCompleteListener(this) { tarea ->
                if (tarea.isSuccessful) {
                    val documentos = tarea.result
                    if (documentos == null || documentos.isEmpty) {
                        txtRespuesta.text = getString(R.string.ia_sin_registros)
                        btnGenerar.isEnabled = true
                        return@addOnCompleteListener
                    }

                    val listaTexto = StringBuilder()
                    for (doc in documentos) {
                        val nombre = doc.getString("nombre") ?: ""
                        val categoria = doc.getString("categoria") ?: ""
                        val dificultad = doc.getString("dificultad") ?: ""
                        val descripcion = doc.getString("descripcion") ?: ""

                        val ingredientesRaw = doc.get("ingredientes") as? List<*> ?: emptyList<Any>()
                        var pesoTotalOriginal = 0.0
                        val ingredientesTexto = ingredientesRaw.mapNotNull { item ->
                            val mapa = item as? Map<*, *> ?: return@mapNotNull null
                            val nombreIng = mapa["nombre"] as? String ?: return@mapNotNull null
                            val gramaje = (mapa["gramaje"] as? Number)?.toDouble() ?: 0.0
                            val porcentaje = (mapa["porcentaje"] as? Number)?.toDouble() ?: 0.0
                            pesoTotalOriginal += gramaje
                            "$nombreIng ${formatearNumero(gramaje)}gr (${formatearNumero(porcentaje)}%)"
                        }.joinToString(", ")

                        listaTexto.append("- ")
                            .append(nombre)
                            .append(" (")
                            .append(categoria)
                            .append(", ")
                            .append(dificultad)
                            .append("): ")
                            .append(descripcion)
                        if (ingredientesTexto.isNotEmpty()) {
                            listaTexto.append(". Total original: ")
                                .append(formatearNumero(pesoTotalOriginal))
                                .append("gr. Ingredientes: ")
                                .append(ingredientesTexto)
                        }
                        listaTexto.append("\n")
                    }

                    consultarGemini(peticion, listaTexto.toString().trim())
                } else {
                    txtRespuesta.text = getString(R.string.ia_error)
                    btnGenerar.isEnabled = true
                }
            }
    }

    private fun consultarGemini(peticion: String, listaRecetas: String) {
        val instruccion = getString(R.string.ia_instruccion, peticion, listaRecetas)
        val modelo = Firebase.ai(backend = GenerativeBackend.googleAI())
            .generativeModel(getString(R.string.ia_modelo))

        lifecycleScope.launch {
            try {
                val respuesta = modelo.generateContent(instruccion)
                val texto = respuesta.text?.trim()
                txtRespuesta.text = if (texto.isNullOrEmpty()) {
                    getString(R.string.ia_error)
                } else {
                    texto
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                txtRespuesta.text = getString(R.string.ia_error)
            } finally {
                btnGenerar.isEnabled = true
            }
        }
    }

    private fun formatearNumero(valor: Double): String {
        return if (valor % 1.0 == 0.0) {
            valor.toInt().toString()
        } else {
            valor.toString()
        }
    }

    fun tabRecetasOnClick(view: View) {
        val intent = Intent(this, Catalogo::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        startActivity(intent)
        finish()
    }

    fun tabAgregarOnClick(view: View) {
        val intent = Intent(this, Agregar::class.java)
        startActivity(intent)
    }

    fun tabVolverOnClick(view: View) {
        finish()
    }
}
