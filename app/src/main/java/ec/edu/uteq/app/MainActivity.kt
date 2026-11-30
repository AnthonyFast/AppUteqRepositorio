package ec.edu.uteq.app

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.fragment.app.commit
import ec.edu.uteq.app.databinding.ActivityMainBinding
import ec.edu.uteq.app.ui.NoticiasFragment
import ec.edu.uteq.app.ui.RevistasFragment
import ec.edu.uteq.app.ui.VideosFragment

/**
 * Actividad principal: aloja las 3 pantallas y cambia entre ellas con un BottomNavigationView.
 * Los fragments se muestran/ocultan (no se recrean) para no repetir la consulta al cambiar de pestaña.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Deja espacio para la barra de estado (la barra inferior la gestiona el BottomNavigationView).
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.updatePadding(left = barras.left, top = barras.top, right = barras.right)
            insets
        }

        binding.bottomNav.setOnItemSelectedListener { item ->
            mostrar(item.itemId)
            true
        }
        binding.bottomNav.setOnItemReselectedListener { /* nada: ya está visible */ }

        // "Noticias" ya viene seleccionada por defecto, así que se muestra directamente
        // (asignar selectedItemId solo dispararía el listener de reselección).
        if (savedInstanceState == null) {
            mostrar(R.id.nav_noticias)
        }
    }

    private fun mostrar(itemId: Int) {
        val tag = itemId.toString()
        val fm = supportFragmentManager
        fm.commit {
            setReorderingAllowed(true)
            fm.fragments.forEach { hide(it) }
            val existente = fm.findFragmentByTag(tag)
            if (existente != null) show(existente) else add(R.id.contenedor, crearFragment(itemId), tag)
        }
    }

    private fun crearFragment(itemId: Int): Fragment = when (itemId) {
        R.id.nav_videos -> VideosFragment()
        R.id.nav_revistas -> RevistasFragment()
        else -> NoticiasFragment()
    }
}
