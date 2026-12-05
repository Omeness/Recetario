package com.example.recetario

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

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
