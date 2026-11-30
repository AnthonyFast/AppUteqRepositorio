package ec.edu.uteq.app.ui

import android.widget.ListView
import ec.edu.uteq.app.R
import ec.edu.uteq.app.adapters.VideosAdapter
import ec.edu.uteq.app.data.UteqRepository

/** Pantalla 2: últimos 10 resúmenes semanales en video (tabla `videos_youtube`). */
class VideosFragment : BaseListaFragment() {

    override val layoutEncabezado = R.layout.header_videos
    private lateinit var adapter: VideosAdapter

    override fun configurarLista(lista: ListView) {
        adapter = VideosAdapter(requireContext())
        lista.adapter = adapter
    }

    override suspend fun cargarDatos(): Int {
        val videos = UteqRepository.obtenerVideos()
        adapter.actualizar(videos)
        return videos.size
    }
}
