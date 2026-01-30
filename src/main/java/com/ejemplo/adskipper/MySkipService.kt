package com.ejemplo.adskipper

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.content.Context
import android.util.Log

class MySkipService : AccessibilityService() {

    private var lastProcessTime: Long = 0

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val prefs = getSharedPreferences("AdSkipperPrefs", Context.MODE_PRIVATE)

        // 1. ¿Está encendido?
        if (!prefs.getBoolean("ESTADO_ACTIVO", true)) return

        // 2. Optimización (500ms delay)
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastProcessTime < 500) return
        lastProcessTime = currentTime

        val rootNode = rootInActiveWindow ?: return

        // LISTA SEGURA: Solo lo que realmente es un botón para saltar
        val skipKeywords = listOf("Omitir", "Skip", "Saltar", "Saltar anuncio", "Skip Ad")

        // Buscamos y Clicamos
        for (word in skipKeywords) {
            val list = rootNode.findAccessibilityNodeInfosByText(word)

            for (node in list) {
                // VERIFICACIÓN ESTRICTA: ¿Es clicable?
                // Esto evita tocar textos de comentarios o títulos
                if (performClick(node)) {
                    // Si logramos hacer click, sumamos y nos vamos
                    val currentCount = prefs.getInt("CONTADOR_ANUNCIOS", 0)
                    prefs.edit().putInt("CONTADOR_ANUNCIOS", currentCount + 1).apply()
                    Log.d("AdSkipper", "¡Saltado! Total: ${currentCount + 1}")
                    return
                }
            }
        }
    }

    private fun performClick(node: AccessibilityNodeInfo): Boolean {
        if (node.isClickable) {
            node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            return true
        }
        val parent = node.parent
        if (parent != null && parent.isClickable) {
            parent.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            return true
        }
        return false
    }

    override fun onInterrupt() {
        // Nada que hacer aquí
    }
}