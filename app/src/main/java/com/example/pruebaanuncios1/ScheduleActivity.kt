package com.example.pruebaanuncios1

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.github.chrisbanes.photoview.PhotoView

class ScheduleActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_schedule)

        val photoView = findViewById<PhotoView>(R.id.photo_view)
        val btnSelect = findViewById<Button>(R.id.btnSelectImage)
        val sharedPref = getSharedPreferences("Configuracion", Context.MODE_PRIVATE)

        // 1. Cargar la foto si ya existe una guardada
        val savedUriString = sharedPref.getString("uri_horario", null)
        if (savedUriString != null) {
            val savedUri = Uri.parse(savedUriString)
            try {
                // Intentar mantener el permiso de lectura
                contentResolver.takePersistableUriPermission(
                    savedUri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
                photoView.setImageURI(savedUri)
            } catch (e: Exception) {
                // Si el permiso expiró o el archivo no existe, no hacemos nada
                e.printStackTrace()
            }
        }

        // 2. Configuramos el selector de archivos explícitamente
        // Especificamos <Array<String>, Uri?> para que no haya error de inferencia
        val pickImage = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
            uri?.let {
                // Guardar en memoria
                sharedPref.edit().putString("uri_horario", it.toString()).apply()

                // Pedir permiso persistente
                try {
                    contentResolver.takePersistableUriPermission(
                        it,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (e: Exception) {
                    e.printStackTrace()
                }

                photoView.setImageURI(it)
            }
        }

        btnSelect.setOnClickListener {
            // "image/*" indica que solo queremos ver fotos
            pickImage.launch(arrayOf("image/*"))
        }
    }
}