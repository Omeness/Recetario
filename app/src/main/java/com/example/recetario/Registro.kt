package com.example.recetario

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.CheckBox
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class Registro : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_registro)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    fun crearCuentaOnClick(view: View) {

        //region --VARIABLES--
        val edtNombreRegistro = findViewById<EditText>(R.id.edtNombreRegistro)
        val edtCorreoRegistro = findViewById<EditText>(R.id.edtCorreoRegistro)
        val edtContrasenaRegistro = findViewById<EditText>(R.id.edtContrasenaRegistro)
        val edtRepeatContrasenaRegistro = findViewById<EditText>(R.id.edtRepeatContrasenaRegistro)
        val rgNivelConocimiento = findViewById<RadioGroup>(R.id.rgNivelConocimiento)
        val rbElegido = findViewById<RadioButton>(rgNivelConocimiento.checkedRadioButtonId)
        val chkTerminos = findViewById<CheckBox>(R.id.chkTerminosRegistro)

        val nombre = edtNombreRegistro.text.toString().trim()
        val correo = edtCorreoRegistro.text.toString().trim()
        val contrasena = edtContrasenaRegistro.text.toString().trim()
        val repetirContrasena = edtRepeatContrasenaRegistro.text.toString().trim()
        val nivelConocimiento = rbElegido.text.toString().trim()
        //endregion --VARIABLES--

        //region --VALIDACIONES--
        // NOMBRE
        if (nombre.isEmpty()){
            edtNombreRegistro.error = "El campo no puede estar vacío"
            edtNombreRegistro.requestFocus()
            return
        }

        // CORREO
        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()){
            edtCorreoRegistro.error = "El correo no es valido"
            edtCorreoRegistro.requestFocus()
            return
        }

        // CONTRASEÑA
        if (contrasena.length < 6){
            edtContrasenaRegistro.error = "Mínimo 6 caracteres"
            edtContrasenaRegistro.requestFocus()
            return
        }

        // REPETIR CONTRASEÑA
        if (contrasena!=repetirContrasena){
            edtRepeatContrasenaRegistro.error = "Las contraseñas no coinciden"
            edtRepeatContrasenaRegistro.requestFocus()
            return
        }

        // TÉRMINOS Y CONDICIONES
        if (!chkTerminos.isChecked){
            Toast.makeText(this, "Debes aceptar términos y condiciones", Toast.LENGTH_LONG).show()
            return
        }
        //endregion --VALIDACIONES--
    }

    fun txtIngresarOnClick(view: View) {
        val intent = Intent(this, Login::class.java)
        startActivity(intent)
        finish()
    }

    fun btnCrearCuentaOnClick(view: View) {
        val intent = Intent(this, Catalogo::class.java)
        startActivity(intent)
        finish()
    }
}