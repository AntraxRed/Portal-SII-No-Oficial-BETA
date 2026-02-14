package com.example.pruebaanuncios1

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

// Añadimos "private val onTaskChanged: () -> Unit" al constructor
class TareaAdapter(
    private val tareas: MutableList<Tarea>,
    private val onTaskChanged: () -> Unit // <--- Función de aviso
) : RecyclerView.Adapter<TareaAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val nombre: TextView = view.findViewById(R.id.tvNombreTarea)
        val fechaHora: TextView = view.findViewById(R.id.tvFechaHora)
        val checkbox: CheckBox = view.findViewById(R.id.cbTarea)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_tarea, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val tarea = tareas[position]
        holder.nombre.text = tarea.nombre
        holder.fechaHora.text = "📅 ${tarea.fecha} - ${tarea.hora}"

        holder.checkbox.setOnCheckedChangeListener(null)
        holder.checkbox.isChecked = tarea.isCompleted
        actualizarEstiloTexto(holder.nombre, tarea.isCompleted)

        holder.checkbox.setOnCheckedChangeListener { _, isChecked ->
            tarea.isCompleted = isChecked
            actualizarEstiloTexto(holder.nombre, isChecked)

            // LLAMAMOS AL AVISO: Esto activará el "guardarTareas()" en la Activity
            onTaskChanged()
        }
    }

    private fun actualizarEstiloTexto(textView: TextView, completado: Boolean) {
        if (completado) {
            textView.paintFlags = textView.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            textView.setTextColor(android.graphics.Color.GRAY)
        } else {
            textView.paintFlags = textView.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            textView.setTextColor(android.graphics.Color.parseColor("#333333"))
        }
    }

    override fun getItemCount() = tareas.size
}