package ec.edu.uteq.app.ui

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.ListView
import android.widget.Toast
import androidx.annotation.LayoutRes
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import ec.edu.uteq.app.R
import ec.edu.uteq.app.databinding.FragmentListaBinding
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/**
 * Pantalla base: encabezado + ListView con carga, "deslizar para actualizar",
 * estado vacío y manejo de errores. Cada pantalla solo define su encabezado,
 * su adaptador y su consulta.
 */
abstract class BaseListaFragment : Fragment(R.layout.fragment_lista) {

    @get:LayoutRes
    protected abstract val layoutEncabezado: Int

    /** Asigna el adaptador personalizado al ListView. */
    protected abstract fun configurarLista(lista: ListView)

    /** Consulta Supabase, llena el adaptador y devuelve cuántos elementos llegaron. */
    protected abstract suspend fun cargarDatos(): Int

    private var _binding: FragmentListaBinding? = null
    private val binding get() = _binding!!
    private var cargado = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentListaBinding.bind(view)
        LayoutInflater.from(requireContext()).inflate(layoutEncabezado, binding.contenedorEncabezado, true)

        binding.swipeRefresh.setColorSchemeResources(R.color.uteq_green, R.color.uteq_gold)
        binding.swipeRefresh.setOnRefreshListener { cargar(desdeSwipe = true) }
        binding.btnReintentar.setOnClickListener { cargar() }

        configurarLista(binding.lista)
        cargado = false
        cargar()
    }

    private fun cargar(desdeSwipe: Boolean = false) {
        viewLifecycleOwner.lifecycleScope.launch {
            binding.layoutEstado.isVisible = false
            binding.progreso.isVisible = !desdeSwipe && !cargado
            try {
                val total = cargarDatos() // la consulta corre en Dispatchers.IO (ver UteqRepository)
                cargado = true
                if (total == 0) mostrarEstado(getString(R.string.lista_vacia), conBoton = false)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("UTEQ", "Error al consultar Supabase", e)
                val mensaje = getString(R.string.error_carga, e.message ?: e.javaClass.simpleName)
                Toast.makeText(requireContext(), mensaje, Toast.LENGTH_LONG).show()
                if (!cargado) mostrarEstado(getString(R.string.error_carga_corto), conBoton = true)
            } finally {
                binding.progreso.isVisible = false
                binding.swipeRefresh.isRefreshing = false
            }
        }
    }

    private fun mostrarEstado(texto: String, conBoton: Boolean) {
        binding.tvEstado.text = texto
        binding.btnReintentar.isVisible = conBoton
        binding.layoutEstado.isVisible = true
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
