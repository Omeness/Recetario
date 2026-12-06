package com.example.recetario

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    fun btnIngresarOnClick(view: View) {
        val intent = Intent(this, Catalogo::class.java)
        startActivity(intent)
        finish()
    }

    fun btnRegistrarseOnClick(view: View) {
        val intent = Intent(this, Registro::class.java)
        startActivity(intent)
        finish()
    }

    fun btnIaIntegradaOnClick(view: View) {
        val intent = Intent(this, IA::class.java)
        startActivity(intent)
    }
}
