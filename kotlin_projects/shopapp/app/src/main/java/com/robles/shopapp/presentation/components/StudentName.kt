// presentation/components/StudentName.kt
package com.robles.shopapp.presentation.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.robles.shopapp.theme.Accent

/** Nombre completo del estudiante, autor de la aplicación. */
const val STUDENT_NAME = "Romeo Israel Robles Padilla"

/** Firma visible en las pantallas principales. */
@Composable
fun StudentName(modifier: Modifier = Modifier) {
    Text(
        text       = STUDENT_NAME,
        style      = MaterialTheme.typography.bodySmall,
        fontWeight = FontWeight.SemiBold,
        color      = Accent,
        modifier   = modifier,
    )
}
