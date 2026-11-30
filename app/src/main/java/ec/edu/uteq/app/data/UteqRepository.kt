package ec.edu.uteq.app.data

import ec.edu.uteq.app.models.Noticia
import ec.edu.uteq.app.models.Revista
import ec.edu.uteq.app.models.VideoYoutube
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Consultas a las tablas de Supabase. Todas se ejecutan en Dispatchers.IO. */
object UteqRepository {

    private const val LIMITE = 10L

    /** Solo se muestran las noticias publicadas en la página oficial de la UTEQ. */
    private const val PREFIJO_NOTICIA_OFICIAL = "https://www.uteq.edu.ec/es/comunicacion/noticia/"

    /** Solo videos con enlace directo a YouTube (watch o shorts), no búsquedas de ejemplo. */
    private const val PREFIJO_VIDEO = "https://www.youtube.com/watch?v="
    private const val PREFIJO_SHORT = "https://www.youtube.com/shorts/"

    /** Solo las ediciones publicadas en la web de la UTEQ (PDF oficial). */
    private const val PREFIJO_REVISTA_OFICIAL = "https://www.uteq.edu.ec/revista-uteq/"

    private val supabase get() = SupabaseClient.client

    suspend fun obtenerNoticias(): List<Noticia> = withContext(Dispatchers.IO) {
        supabase.from("noticias")
            .select {
                filter { like("enlace", "$PREFIJO_NOTICIA_OFICIAL%") }
                order("fecha_publicacion", Order.DESCENDING)
                order("id", Order.DESCENDING)
                limit(LIMITE)
            }
            .decodeList<Noticia>()
    }

    suspend fun obtenerVideos(): List<VideoYoutube> = withContext(Dispatchers.IO) {
        supabase.from("videos_youtube")
            .select {
                filter {
                    or {
                        like("enlace", "$PREFIJO_VIDEO%")
                        like("enlace", "$PREFIJO_SHORT%")
                    }
                }
                order("fecha_publicacion", Order.DESCENDING)
                order("id", Order.DESCENDING)
                limit(LIMITE)
            }
            .decodeList<VideoYoutube>()
    }

    suspend fun obtenerRevistas(): List<Revista> = withContext(Dispatchers.IO) {
        supabase.from("revistas")
            .select {
                filter { like("enlace", "$PREFIJO_REVISTA_OFICIAL%") }
                order("anio", Order.DESCENDING)
                order("mes", Order.DESCENDING)
                limit(LIMITE)
            }
            .decodeList<Revista>()
    }
}
