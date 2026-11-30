package ec.edu.uteq.app.data

import ec.edu.uteq.app.BuildConfig
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest

/**
 * Cliente único (singleton) de Supabase para toda la app.
 * La URL y la key vienen de local.properties a través de BuildConfig.
 */
object SupabaseClient {
    val client: io.github.jan.supabase.SupabaseClient by lazy {
        createSupabaseClient(
            supabaseUrl = BuildConfig.SUPABASE_URL,
            supabaseKey = BuildConfig.SUPABASE_KEY
        ) {
            install(Postgrest)
        }
    }
}
