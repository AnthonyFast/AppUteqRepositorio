package ec.edu.uteq.app.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.widget.ImageView
import android.widget.Toast
import androidx.core.net.toUri
import com.bumptech.glide.Glide
import ec.edu.uteq.app.R
import java.text.SimpleDateFormat
import java.util.Locale

private val LOCALE_ES: Locale = Locale.forLanguageTag("es-EC")

/** "2026-11-26" -> "26 de noviembre de 2026". Si no se puede leer, devuelve el texto original. */
fun formatearFecha(fechaIso: String): String = try {
    val entrada = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val salida = SimpleDateFormat("d 'de' MMMM 'de' yyyy", LOCALE_ES)
    entrada.parse(fechaIso)?.let { salida.format(it) } ?: fechaIso
} catch (e: Exception) {
    fechaIso
}

/** Abre un enlace externo (navegador, app de YouTube, visor PDF...) con Intent.ACTION_VIEW. */
fun Context.abrirEnlace(url: String) {
    if (url.isBlank()) {
        Toast.makeText(this, R.string.error_enlace_vacio, Toast.LENGTH_SHORT).show()
        return
    }
    try {
        startActivity(Intent(Intent.ACTION_VIEW, url.trim().toUri()))
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(this, R.string.error_sin_app, Toast.LENGTH_SHORT).show()
    }
}

/** Carga una imagen remota con Glide, con placeholder mientras descarga e imagen de error si falla. */
fun ImageView.cargarImagen(url: String) {
    Glide.with(this)
        .load(url)
        .placeholder(R.drawable.img_placeholder)
        .error(R.drawable.img_error)
        .centerCrop()
        .into(this)
}
