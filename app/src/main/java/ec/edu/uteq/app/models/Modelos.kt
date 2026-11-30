package ec.edu.uteq.app.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.text.DateFormatSymbols
import java.util.Locale

/**
 * Tipos usados:
 *  - bigint       -> Long
 *  - int          -> Int
 *  - text         -> String
 *  - date         -> String  ("2026-11-26")
 *  - timestamptz  -> String  ("2026-11-30T22:39:00.123456+00:00")
 * created_at es nullable con default = null: así el modelo sirve aunque
 * no selecciones esa columna en la consulta.
 */

@Serializable
data class Noticia(
    @SerialName("id") val id: Long,
    @SerialName("categoria") val categoria: String,
    @SerialName("titular") val titular: String,
    @SerialName("imagen_url") val imagenUrl: String,
    @SerialName("fecha_publicacion") val fechaPublicacion: String,
    @SerialName("enlace") val enlace: String,
    @SerialName("created_at") val createdAt: String? = null
)

@Serializable
data class VideoYoutube(
    @SerialName("id") val id: Long,
    @SerialName("titulo") val titulo: String,
    @SerialName("imagen_url") val imagenUrl: String,
    @SerialName("fecha_publicacion") val fechaPublicacion: String,
    @SerialName("enlace") val enlace: String,
    @SerialName("created_at") val createdAt: String? = null
)

@Serializable
data class Revista(
    @SerialName("id") val id: Long,
    @SerialName("titulo") val titulo: String,
    @SerialName("imagen_url") val imagenUrl: String,
    @SerialName("anio") val anio: Int,
    @SerialName("mes") val mes: Int,
    @SerialName("enlace") val enlace: String,
    @SerialName("created_at") val createdAt: String? = null
) {
    /** "Noviembre 2026" — el nombre del mes se calcula aquí, no se guarda en la BD. */
    val mesAnioTexto: String
        get() {
            val nombre = DateFormatSymbols(Locale("es", "EC")).months[mes - 1]
            return nombre.replaceFirstChar { it.uppercase() } + " " + anio
        }
}

/*
 * Ejemplo de consulta con supabase-kt (equivale a los SELECT del script):
 *
 * val noticias = supabase.from("noticias")
 *     .select {
 *         order("fecha_publicacion", Order.DESCENDING)
 *         order("id", Order.DESCENDING)
 *         limit(10)
 *     }
 *     .decodeList<Noticia>()
 *
 * val revistas = supabase.from("revistas")
 *     .select {
 *         order("anio", Order.DESCENDING)
 *         order("mes", Order.DESCENDING)
 *         limit(10)
 *     }
 *     .decodeList<Revista>()
 */
