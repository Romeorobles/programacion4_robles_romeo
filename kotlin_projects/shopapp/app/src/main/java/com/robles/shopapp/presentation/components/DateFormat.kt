// presentation/components/DateFormat.kt
package com.robles.shopapp.presentation.components

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Convierte la fecha UTC que envía ShopAPI ("2026-12-30T12:55:01.123456Z")
 * a la hora local del dispositivo.
 */
fun formatApiDate(value: String, pattern: String): String = runCatching {
    Instant.parse(value)
        .atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern(pattern, Locale("es")))
}.getOrDefault(value.take(10))
