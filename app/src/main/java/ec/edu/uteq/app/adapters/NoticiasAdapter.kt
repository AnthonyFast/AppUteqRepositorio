package ec.edu.uteq.app.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import ec.edu.uteq.app.R
import ec.edu.uteq.app.models.Noticia
import ec.edu.uteq.app.util.abrirEnlace
import ec.edu.uteq.app.util.cargarImagen
import ec.edu.uteq.app.util.formatearFecha

class NoticiasAdapter(private val context: Context) : BaseAdapter() {

    private val items = mutableListOf<Noticia>()

    fun actualizar(nuevas: List<Noticia>) {
        items.clear()
        items.addAll(nuevas)
        notifyDataSetChanged()
    }

    override fun getCount() = items.size
    override fun getItem(position: Int) = items[position]
    override fun getItemId(position: Int) = items[position].id

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view: View
        val holder: ViewHolder
        if (convertView == null) {
            view = LayoutInflater.from(context).inflate(R.layout.item_noticia, parent, false)
            holder = ViewHolder(view)
            view.tag = holder
        } else {
            view = convertView
            holder = view.tag as ViewHolder
        }

        val noticia = items[position]
        holder.categoria.text = noticia.categoria
        holder.categoria.setTextColor(ContextCompat.getColor(context, colorCategoria(noticia.categoria)))
        holder.titular.text = noticia.titular
        holder.fecha.text = context.getString(R.string.publicada_el, formatearFecha(noticia.fechaPublicacion))
        holder.imagen.cargarImagen(noticia.imagenUrl)
        holder.imagen.contentDescription = noticia.titular

        val abrir = View.OnClickListener { context.abrirEnlace(noticia.enlace) }
        holder.enlace.setOnClickListener(abrir)
        holder.iconoEnlace.setOnClickListener(abrir)
        return view
    }

    /** Cada categoría con su color, como en la imagen de referencia. */
    private fun colorCategoria(categoria: String): Int = when (categoria.trim().lowercase()) {
        "institucional" -> R.color.cat_institucional
        "académico", "académica", "academico", "academica" -> R.color.cat_academica
        "investigación", "investigacion" -> R.color.cat_investigacion
        "vinculación", "vinculacion" -> R.color.cat_vinculacion
        "deportes" -> R.color.cat_deportes
        "cultura" -> R.color.cat_cultura
        else -> R.color.uteq_green
    }

    private class ViewHolder(v: View) {
        val categoria: TextView = v.findViewById(R.id.tvCategoria)
        val titular: TextView = v.findViewById(R.id.tvTitular)
        val imagen: ImageView = v.findViewById(R.id.ivPortada)
        val fecha: TextView = v.findViewById(R.id.tvFecha)
        val enlace: TextView = v.findViewById(R.id.tvEnlace)
        val iconoEnlace: ImageView = v.findViewById(R.id.ivIconoEnlace)
    }
}
