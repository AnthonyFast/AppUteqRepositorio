package ec.edu.uteq.app.ui

import android.widget.ListView
import ec.edu.uteq.app.R
import ec.edu.uteq.app.adapters.RevistasAdapter
import ec.edu.uteq.app.data.UteqRepository

/** Pantalla 3: últimas 10 ediciones de la revista (tabla `revistas`). */
class RevistasFragment : BaseListaFragment() {

    override val layoutEncabezado = R.layout.header_revistas
    private lateinit var adapter: RevistasAdapter

    override fun configurarLista(lista: ListView) {
        adapter = RevistasAdapter(requireContext())
        lista.adapter = adapter
    }

    override suspend fun cargarDatos(): Int {
        val revistas = UteqRepository.obtenerRevistas()
        adapter.actualizar(revistas)
        return revistas.size
    }
}
