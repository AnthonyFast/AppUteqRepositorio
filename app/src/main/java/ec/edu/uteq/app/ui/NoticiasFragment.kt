package ec.edu.uteq.app.ui

import android.widget.ListView
import ec.edu.uteq.app.R
import ec.edu.uteq.app.adapters.NoticiasAdapter
import ec.edu.uteq.app.data.UteqRepository

/** Pantalla 1: últimas 10 noticias (tabla `noticias`). */
class NoticiasFragment : BaseListaFragment() {

    override val layoutEncabezado = R.layout.header_noticias
    private lateinit var adapter: NoticiasAdapter

    override fun configurarLista(lista: ListView) {
        adapter = NoticiasAdapter(requireContext())
        lista.adapter = adapter
    }

    override suspend fun cargarDatos(): Int {
        val noticias = UteqRepository.obtenerNoticias()
        adapter.actualizar(noticias)
        return noticias.size
    }
}
