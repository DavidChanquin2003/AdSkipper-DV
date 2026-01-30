package com.ejemplo.adskipper

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.content.Context
import android.widget.Button
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import android.content.Intent
import android.provider.Settings
import androidx.appcompat.app.AlertDialog

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val switchEnable = findViewById<Switch>(R.id.switchEnable)
        val btnReset = findViewById<Button>(R.id.btnReset)
        val btnOpenSettings = findViewById<Button>(R.id.btnOpenSettings)
        val btnOpenAccessibility = findViewById<Button>(R.id.btnOpenAccessibility)
        val btnHelp = findViewById<TextView>(R.id.btnHelp)

        val prefs = getSharedPreferences("AdSkipperPrefs", Context.MODE_PRIVATE)

        // 1. Switch
        val isActive = prefs.getBoolean("ESTADO_ACTIVO", true)
        switchEnable.isChecked = isActive
        switchEnable.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("ESTADO_ACTIVO", isChecked).apply()
        }

        // 2. Reset (Ahora también resetea el tiempo visualmente)
        btnReset.setOnClickListener {
            prefs.edit().putInt("CONTADOR_ANUNCIOS", 0).apply()
            actualizarContador()
            Toast.makeText(this, "Contador reiniciado", Toast.LENGTH_SHORT).show()
        }

        // 3. Botones Config
        btnOpenSettings.setOnClickListener {
            try {
                val intent = Intent(Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS)
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
                Toast.makeText(this, "Busca AdSkipper -> Info de la app", Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                val intent = Intent(Settings.ACTION_SETTINGS)
                startActivity(intent)
            }
        }

        btnOpenAccessibility.setOnClickListener {
            try {
                val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                startActivity(intent)
                Toast.makeText(this, "Busca AdSkipper y actívalo", Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                Toast.makeText(this, "No se pudo abrir accesibilidad", Toast.LENGTH_SHORT).show()
            }
        }

        // 4. Ayuda
        btnHelp.setOnClickListener {
            mostrarDialogoAyuda()
        }
    }

    override fun onResume() {
        super.onResume()
        actualizarContador()
    }

    // --- AQUÍ ESTÁ LA NUEVA LÓGICA DE TIEMPO ---
    private fun actualizarContador() {
        val prefs = getSharedPreferences("AdSkipperPrefs", Context.MODE_PRIVATE)
        val count = prefs.getInt("CONTADOR_ANUNCIOS", 0)

        // Actualizamos el número grande
        val txtCounter = findViewById<TextView>(R.id.txtCounter)
        txtCounter.text = count.toString()

        // CALCULAMOS EL TIEMPO AHORRADO
        // Asumimos 5 segundos por anuncio
        val totalSeconds = count * 5
        val minutes = totalSeconds / 60
        val remainingSeconds = totalSeconds % 60

        val txtTimeSaved = findViewById<TextView>(R.id.txtTimeSaved)

        // Formato bonito: si pasa de 60s, mostramos minutos
        if (minutes > 0) {
            txtTimeSaved.text = "Tiempo de vida ahorrado: ${minutes}m ${remainingSeconds}s"
        } else {
            txtTimeSaved.text = "Tiempo de vida ahorrado: ${totalSeconds}s"
        }
    }

    private fun mostrarDialogoAyuda() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Guía de Solución de Problemas")
        builder.setMessage(
            "⚠️ SOBRE PLAY PROTECT:\n" +
                    "Al ser una app creada por un desarrollador independiente (y no estar en Play Store), Google puede marcarla como desconocida. Es normal. \n\n" +
                    "🔧 ACTIVACIÓN:\n" +
                    "1. Ve a Configuración > Apps > AdSkipper > 3 puntos > 'Permitir ajustes restringidos'.\n" +
                    "2. Ve a Accesibilidad > Apps instaladas > AdSkipper > ACTIVAR.\n\n" +
                    "💡 Xiaomi/Redmi: Activa 'Inicio Automático' en la info de la app para que no se cierre."
        )
        builder.setPositiveButton("Entendido") { dialog, _ ->
            dialog.dismiss()
        }
        builder.create().show()
    }
}