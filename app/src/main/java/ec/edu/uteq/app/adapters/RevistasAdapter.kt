package ec.edu.uteq.app.adapters

import android.content.Context
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView
import ec.edu.uteq.app.R
import ec.edu.uteq.app.models.Revista
import ec.edu.uteq.app.util.abrirEnlace
import ec.edu.uteq.app.util.cargarImagen

class RevistasAdapter(private val context: Context) : BaseAdapter() {

    private val items = mutableListOf<Revista>()

    fun actualizar(nuevas: List<Revista>) {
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
            view = LayoutInflater.from(context).inflate(R.layout.item_revista, parent, false)
            holder = ViewHolder(view)
            view.tag = holder
        } else {
            view = convertView
            holder = view.tag as ViewHolder
        }

        val revista = items[position]
        holder.titulo.text = revista.titulo
        holder.mesAnio.text = revista.mesAnioTexto // "Noviembre 2026", calculado en el modelo
        holder.enlace.text = revista.enlace
        holder.portada.cargarImagen(revista.imagenUrl)
        holder.portada.contentDescription = revista.titulo

        val abrir = View.OnClickListener { context.abrirEnlace(revista.enlace) }
        holder.enlace.setOnClickListener(abrir)
        holder.iconoEnlace.setOnClickListener(abrir)
        holder.portada.setOnClickListener(abrir)
        return view
    }

    private class ViewHolder(v: View) {
        val portada: ImageView = v.findViewById(R.id.ivPortada)
        val titulo: TextView = v.findViewById(R.id.tvTitulo)
        val mesAnio: TextView = v.findViewById(R.id.tvMesAnio)
        val enlace: TextView = v.findViewById(R.id.tvEnlace)
        val iconoEnlace: ImageView = v.findViewById(R.id.ivIconoEnlace)

        init {
            enlace.paintFlags = enlace.paintFlags or Paint.UNDERLINE_TEXT_FLAG
        }
    }
}
