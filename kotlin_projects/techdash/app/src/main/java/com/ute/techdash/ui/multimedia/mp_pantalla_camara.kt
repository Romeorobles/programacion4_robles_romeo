package com.ute.techdash.ui.multimedia

import android.net.Uri
import android.util.Log
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.io.File

// mp página 17 — Cámara para fotografiar el partido.
// Muestra el marcador encima de la vista previa y nombra la foto con los equipos.
@Composable
fun MpPantallaCamara(
    local:        String = "Barcelona SC",
    visitante:    String = "Emelec",
    onFotoTomada: (Uri) -> Unit,
    onCerrar:     () -> Unit
) {
    val context        = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var captura      by remember { mutableStateOf<ImageCapture?>(null) }
    var frontal      by remember { mutableStateOf(false) }
    var guardando    by remember { mutableStateOf(false) }
    var fotosTomadas by remember { mutableIntStateOf(0) }

    val vistaPrevia = remember {
        PreviewView(context).apply { scaleType = PreviewView.ScaleType.FILL_CENTER }
    }

    LaunchedEffect(frontal) {
        val futuro = ProcessCameraProvider.getInstance(context)
        futuro.addListener({
            try {
                val proveedor = futuro.get()
                val selector  = if (frontal) CameraSelector.DEFAULT_FRONT_CAMERA
                                else         CameraSelector.DEFAULT_BACK_CAMERA
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = vistaPrevia.surfaceProvider
                }
                val imageCapture = ImageCapture.Builder().build()
                captura = imageCapture
                proveedor.unbindAll()
                if (proveedor.hasCamera(selector)) {
                    proveedor.bindToLifecycle(lifecycleOwner, selector, preview, imageCapture)
                } else {
                    Log.e("LigaPro", "Esa cámara no existe en el dispositivo")
                    if (frontal) frontal = false
                }
            } catch (e: Exception) {
                Log.e("LigaPro", "No se pudo abrir la cámara", e)
            }
        }, ContextCompat.getMainExecutor(context))
    }

    fun fotografiar() {
        val cap = captura ?: return
        guardando = true
        val nombre  = "${local}_vs_${visitante}_${System.currentTimeMillis()}.jpg".replace(" ", "")
        val archivo = File(context.cacheDir.resolve("images").also { it.mkdirs() }, nombre)

        cap.takePicture(
            ImageCapture.OutputFileOptions.Builder(archivo).build(),
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    guardando = false
                    fotosTomadas++
                    onFotoTomada(
                        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", archivo)
                    )
                }
                override fun onError(exc: ImageCaptureException) {
                    guardando = false
                    Log.e("LigaPro", "Error guardando la foto del partido", exc)
                }
            }
        )
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        AndroidView(factory = { vistaPrevia }, modifier = Modifier.fillMaxSize())

        // Marcador superpuesto
        Text(
            "$local vs $visitante · fotos: $fotosTomadas",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xCC0B3D91))
                .padding(horizontal = 16.dp, vertical = 8.dp)
        )

        Row(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(32.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onCerrar) { Icon(Icons.Default.Close, "Cerrar", tint = Color.White) }

            if (guardando) {
                CircularProgressIndicator(color = Color.Yellow, modifier = Modifier.size(80.dp))
            } else {
                Box(
                    Modifier.size(80.dp).clip(CircleShape).background(Color.Yellow)
                        .clickable { fotografiar() }
                )
            }

            IconButton(onClick = { frontal = !frontal }) {
                Icon(Icons.Default.Cameraswitch, "Cambiar cámara", tint = Color.White)
            }
        }
    }
}
