package com.example.pruebaanuncios1

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class CalculatorActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_calculator)

        val btn = findViewById<Button>(R.id.btnCalcular)
        val tvRes = findViewById<TextView>(R.id.tvResultado)

        btn.setOnClickListener {
            val n1 = findViewById<EditText>(R.id.etCal1).text.toString().toDoubleOrNull() ?: 0.0
            val n2 = findViewById<EditText>(R.id.etCal2).text.toString().toDoubleOrNull() ?: 0.0
            val n3 = findViewById<EditText>(R.id.etCal3).text.toString().toDoubleOrNull() ?: 0.0

            val promedio = (n1 + n2 + n3) / 3
            tvRes.text = "Promedio: ${String.format("%.2f", promedio)}"
        }
    }
}