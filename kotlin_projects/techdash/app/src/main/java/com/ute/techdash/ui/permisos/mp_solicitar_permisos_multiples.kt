package com.ute.techdash.ui.permisos

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ute.techdash.utils.MpPermisosLigaPro
import com.ute.techdash.utils.PermisosHelper

// mp página 16 — Varios permisos a la vez para la app del hincha
@Composable
fun MpSolicitarPermisosMultiples() {
    val context  = LocalContext.current
    val permisos = MpPermisosLigaPro.obligatorios + MpPermisosLigaPro.opcionales

    var estado by remember {
        mutableStateOf(permisos.associateWith { PermisosHelper.tienePermiso(context, it) })
    }
    val lanzador = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { resultados -> estado = estado + resultados }

    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Permisos del hincha", style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold)

        estado.forEach { (permiso, concedido) ->
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(MpPermisosLigaPro.nombreHincha(permiso), Modifier.weight(1f))
                Icon(
                    if (concedido) Icons.Default.CheckCircle else Icons.Default.Cancel, null,
                    tint = if (concedido) MaterialTheme.colorScheme.primary
                           else MaterialTheme.colorScheme.error
                )
            }
            HorizontalDivider()
        }

        val faltan = estado.count { !it.value }
        if (faltan > 0) {
            Button(onClick = { lanzador.launch(permisos) }, modifier = Modifier.fillMaxWidth()) {
                Text("Pedir $faltan permiso(s) que faltan")
            }
        } else {
            Text("✅ Todo listo para seguir a tu equipo", fontWeight = FontWeight.SemiBold)
        }
    }
}
