package com.example.recetario

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class Agregar : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_agregar)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    fun tabVolverOnClick(view: View) {
        finish()
    }

    fun btnCancelarOnClick(view: View) {
        val intent = Intent(this, Catalogo::class.java)
        startActivity(intent)
        finish()
    }
    fun tabVolverACatalogo(view: View) {
        val intent = Intent(this, Catalogo::class.java)
        startActivity(intent)
        finish()
    }
    fun btnAgregarReceta(view: View) {
        Toast.makeText(this,"Receta agregada", Toast.LENGTH_LONG).show()
        finish()
    }
}
