package com.example.pruebaanuncios1

import android.Manifest
import android.app.AlarmManager
import android.app.DatePickerDialog
import android.app.PendingIntent
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.*

class AgendaActivity : AppCompatActivity() {

    private lateinit var adapter: TareaAdapter
    private val listaTareas = mutableListOf<Tarea>()

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (!isGranted) {
            Toast.makeText(this, "Aviso: No recibirás alertas visuales", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_agenda)

        verificarPermisosNotificacion()

        val rvTareas = findViewById<RecyclerView>(R.id.rvTareas)
        val btnAgregar = findViewById<Button>(R.id.btnAgregar)
        val btnEliminar = findViewById<Button>(R.id.btnEliminar)

        // Inicializamos el adaptador con una función de callback para guardar cuando se tache algo
        adapter = TareaAdapter(listaTareas) {
            guardarTareas()
        }

        rvTareas.layoutManager = LinearLayoutManager(this)
        rvTareas.adapter = adapter

        // CARGAR TAREAS AL INICIAR
        cargarTareas()

        btnAgregar.setOnClickListener { mostrarDialogoAgregar() }

        btnEliminar.setOnClickListener {
            val inicial = listaTareas.size
            listaTareas.removeAll { it.isCompleted }

            if (listaTareas.size < inicial) {
                adapter.notifyDataSetChanged()
                guardarTareas() // GUARDAR DESPUÉS DE ELIMINAR
                Toast.makeText(this, "Tareas completadas eliminadas", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "No hay tareas tachadas para eliminar", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun verificarPermisosNotificacion() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    private fun mostrarDialogoAgregar() {
        val builder = AlertDialog.Builder(this)
        val view = LayoutInflater.from(this).inflate(R.layout.dialog_add_task, null)

        val etTarea = view.findViewById<EditText>(R.id.etTarea)
        val tvFecha = view.findViewById<TextView>(R.id.tvFechaSeleccionada)
        val tvHora = view.findViewById<TextView>(R.id.tvHoraSeleccionada)

        val calSeleccionada = Calendar.getInstance()

        var fechaTexto = "${calSeleccionada.get(Calendar.DAY_OF_MONTH)}/${calSeleccionada.get(Calendar.MONTH) + 1}/${calSeleccionada.get(Calendar.YEAR)}"
        var horaTexto = "08:00 AM"
        calSeleccionada.set(Calendar.HOUR_OF_DAY, 8)
        calSeleccionada.set(Calendar.MINUTE, 0)
        calSeleccionada.set(Calendar.SECOND, 0)

        tvFecha.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(this, { _, y, m, d ->
                calSeleccionada.set(Calendar.YEAR, y)
                calSeleccionada.set(Calendar.MONTH, m)
                calSeleccionada.set(Calendar.DAY_OF_MONTH, d)
                fechaTexto = "$d/${m + 1}/$y"
                tvFecha.text = "📅 $fechaTexto"
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }

        tvHora.setOnClickListener {
            TimePickerDialog(this, { _, h, min ->
                calSeleccionada.set(Calendar.HOUR_OF_DAY, h)
                calSeleccionada.set(Calendar.MINUTE, min)
                val amPm = if (h < 12) "AM" else "PM"
                val horaDoce = if (h % 12 == 0) 12 else h % 12
                horaTexto = String.format("%02d:%02d %s", horaDoce, min, amPm)
                tvHora.text = "⏰ $horaTexto"
            }, 8, 0, false).show()
        }

        builder.setView(view)
        builder.setPositiveButton("Agregar") { _, _ ->
            val nombre = etTarea.text.toString()
            if (nombre.isNotEmpty()) {
                val nuevaTarea = Tarea(nombre, fechaTexto, horaTexto, false)
                listaTareas.add(nuevaTarea)
                adapter.notifyDataSetChanged()

                guardarTareas() // GUARDAR AL AGREGAR
                programarNotificacion(nombre, calSeleccionada)

                Toast.makeText(this, "Tarea agendada", Toast.LENGTH_SHORT).show()
            }
        }
        builder.setNegativeButton("Cancelar", null)
        builder.show()
    }

    private fun programarNotificacion(nombre: String, calendar: Calendar) {
        val intent = Intent(this, NotificacionReceiver::class.java).apply {
            putExtra("tarea_nombre", nombre)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            this,
            System.currentTimeMillis().toInt(),
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager

        if (calendar.timeInMillis > System.currentTimeMillis()) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
        }
    }

    private fun guardarTareas() {
        val sharedPref = getSharedPreferences("AgendaPrefs", Context.MODE_PRIVATE)
        val editor = sharedPref.edit()
        val gson = Gson()
        val json = gson.toJson(listaTareas)
        editor.putString("lista_tareas", json)
        editor.apply()
    }

    private fun cargarTareas() {
        val sharedPref = getSharedPreferences("AgendaPrefs", Context.MODE_PRIVATE)
        val gson = Gson()
        val json = sharedPref.getString("lista_tareas", null)
        val type = object : TypeToken<MutableList<Tarea>>() {}.type

        if (json != null) {
            val tareasGuardadas: MutableList<Tarea> = gson.fromJson(json, type)
            listaTareas.clear()
            listaTareas.addAll(tareasGuardadas)
            adapter.notifyDataSetChanged()
        }
    }
}