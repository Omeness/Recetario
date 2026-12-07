package com.example.recetario

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth

class Login : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    fun btnIngresarOnClick(view: View) {
        //region --VARIABLES--
        val edtCorreo = findViewById<EditText>(R.id.edtCorreoLogin)
        val edtClave = findViewById<EditText>(R.id.edtClaveLogin)
        val correo = edtCorreo.text.toString()
        val clave = edtClave.text.toString()
        //endregion

        //region --VALIDACIONES--
        if(correo.isEmpty()) {
            edtCorreo.error="Debes ingresar un correo"
            edtCorreo.requestFocus()
            return
        }
        if(!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            edtCorreo.error = "El correo no es válido"
            edtCorreo.requestFocus()
            return
        }
        if(clave.length<6) {
            edtClave.error = "La clave debe ser de mínimo 6 caracteres"
            edtClave.requestFocus()
            return
        }
        //endregion

        val auth = FirebaseAuth.getInstance()
        auth.signInWithEmailAndPassword(correo,clave)
            .addOnCompleteListener(this) {entregado->
                if(entregado.isSuccessful) {
                    Toast.makeText(this,"Hola, $correo", Toast.LENGTH_LONG).show()
                    val intent = Intent(this, Catalogo::class.java)
                    startActivity(intent)
                    finish()
                }else{
                    Toast.makeText(this, "Correo o contraseña incorrectos", Toast.LENGTH_LONG).show() // Muestra un mensaje indicando credenciales inválidas
                }
            }
    }

    fun txtRegistrarseOnClick(view: View) {
        val intent = Intent(this, Registro::class.java)
        startActivity(intent)
        finish()
    }
}