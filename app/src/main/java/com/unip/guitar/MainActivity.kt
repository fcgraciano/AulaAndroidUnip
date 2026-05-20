package com.unip.guitar

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
       override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.calculadora)

        val inputNumero1 = findViewById<EditText>(R.id.etNumero1)
        val inputNumero2 = findViewById<EditText>(R.id.etNumero2)
        val botaoSomar = findViewById<Button>(R.id.btnSomar)
        val textoResultado = findViewById<TextView>(R.id.tvResultado)

        botaoSomar.setOnClickListener {
          val valor1 = inputNumero1.text.toString()
          val valor2 = inputNumero2.text.toString()
          val soma = valor1.toDouble() + valor2.toDouble()
          textoResultado.text = "Resultado: $soma"
        }
    }
}