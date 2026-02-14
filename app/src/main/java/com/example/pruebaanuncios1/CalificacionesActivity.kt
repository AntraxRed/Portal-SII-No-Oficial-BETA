package com.example.pruebaanuncios1

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class CalificacionesActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_calificaciones)

        val container = findViewById<LinearLayout>(R.id.listaMateriasContainer)
        val tvPromedio = findViewById<TextView>(R.id.tvPromedioFinal)

        val sharedPref = getSharedPreferences("MisNotasSII", Context.MODE_PRIVATE)
        val jsonString = sharedPref.getString("lista_materias", null)

        if (jsonString == null) {
            Toast.makeText(this, "No hay datos guardados", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val gson = Gson()
        val tipoLista = object : TypeToken<List<Materia>>() {}.type
        val listaMaterias: List<Materia> = gson.fromJson(jsonString, tipoLista)

        var suma = 0.0
        var contadas = 0
        var ultimoPeriodo = ""

        // RECORREMOS LAS MATERIAS
        for (materia in listaMaterias) {

            // 1. Checar si cambiamos de periodo para poner ENCABEZADO
            if (materia.periodo != ultimoPeriodo) {
                val headerView = LayoutInflater.from(this).inflate(R.layout.item_periodo_header, container, false)
                val tvHeader = headerView.findViewById<TextView>(R.id.tvPeriodoHeader)
                tvHeader.text = materia.periodo
                container.addView(headerView)
                ultimoPeriodo = materia.periodo
            }

            // 2. Inflar la MATERIA normal
            val view = LayoutInflater.from(this).inflate(R.layout.item_calificacion, container, false)
            val tvNombre = view.findViewById<TextView>(R.id.tvNombreMateria)
            val tvCalif = view.findViewById<TextView>(R.id.tvCalificacion)

            tvNombre.text = materia.nombre
            tvCalif.text = materia.promedio

            // Colores
            val nota = materia.promedio.toDoubleOrNull()
            if (nota != null) {
                suma += nota
                contadas++
                if (nota < 8.0) tvCalif.setTextColor(Color.RED)
                else tvCalif.setTextColor(Color.parseColor("#2E7D32"))
            } else {
                tvCalif.setTextColor(Color.GRAY)
            }

            // 3. EVENTO CLICK: Mostrar detalles de Unidades
            view.setOnClickListener {
                mostrarDetalleMateria(materia)
            }

            container.addView(view)
        }

        val promedioFinal = if (contadas > 0) suma / contadas else 0.0
        tvPromedio.text = String.format("%.2f", promedioFinal)
    }

    // Función para mostrar el popup con las unidades
    private fun mostrarDetalleMateria(materia: Materia) {
        val mensaje = StringBuilder()
        mensaje.append("Profesor: ${materia.profesor}\n\n")

        val unidadesNombres = listOf("Unidad 1", "Unidad 2", "Unidad 3", "Unidad 4")

        // Listar las unidades que tenga
        for (i in materia.unidades.indices) {
            if (i < 4) { // Solo mostramos hasta 4 unidades por seguridad
                mensaje.append("${unidadesNombres[i]}:  ${materia.unidades[i]}\n")
            }
        }

        AlertDialog.Builder(this)
            .setTitle(materia.nombre)
            .setMessage(mensaje.toString())
            .setPositiveButton("Cerrar", null)
            .show()
    }
}