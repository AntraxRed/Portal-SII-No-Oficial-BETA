package com.example.pruebaanuncios1

import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class NotesActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notes)

        val etNotas = findViewById<EditText>(R.id.etNotas)
        val btnGuardar = findViewById<Button>(R.id.btnGuardarNota)

        // Cargar nota guardada automáticamente al abrir
        val sharedPref = getSharedPreferences("MisNotas", Context.MODE_PRIVATE)
        val notaGuardada = sharedPref.getString("texto_nota", "")
        etNotas.setText(notaGuardada)

        btnGuardar.setOnClickListener {
            val texto = etNotas.text.toString()

            // Guardar en la memoria del celular
            with (sharedPref.edit()) {
                putString("texto_nota", texto)
                apply()
            }
            Toast.makeText(this, "Nota guardada con éxito", Toast.LENGTH_SHORT).show()
        }
    }
}