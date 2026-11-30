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
import ec.edu.uteq.app.models.VideoYoutube
import ec.edu.uteq.app.util.abrirEnlace
import ec.edu.uteq.app.util.cargarImagen
import ec.edu.uteq.app.util.formatearFecha

class VideosAdapter(private val context: Context) : BaseAdapter() {

    private val items = mutableListOf<VideoYoutube>()

    fun actualizar(nuevos: List<VideoYoutube>) {
        items.clear()
        items.addAll(nuevos)
        notifyDataSetChanged()
    }

    override fun getCount() = items.size
    override fun getItem(position: Int) = items[position]
    override fun getItemId(position: Int) = items[position].id

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view: View
        val holder: ViewHolder
        if (convertView == null) {
            view = LayoutInflater.from(context).inflate(R.layout.item_video, parent, false)
            holder = ViewHolder(view)
            view.tag = holder
        } else {
            view = convertView
            holder = view.tag as ViewHolder
        }

        val video = items[position]
        holder.titulo.text = video.titulo
        holder.fecha.text = context.getString(R.string.publicado_el, formatearFecha(video.fechaPublicacion))
        holder.enlace.text = video.enlace
        holder.miniatura.cargarImagen(video.imagenUrl)
        holder.miniatura.contentDescription = video.titulo

        // El video se abre al tocar la portada (con su botón de play) o el enlace.
        val abrir = View.OnClickListener { context.abrirEnlace(video.enlace) }
        holder.contenedorMiniatura.setOnClickListener(abrir)
        holder.enlace.setOnClickListener(abrir)
        holder.iconoEnlace.setOnClickListener(abrir)
        return view
    }

    private class ViewHolder(v: View) {
        val titulo: TextView = v.findViewById(R.id.tvTitulo)
        val contenedorMiniatura: View = v.findViewById(R.id.flMiniatura)
        val miniatura: ImageView = v.findViewById(R.id.ivMiniatura)
        val fecha: TextView = v.findViewById(R.id.tvFecha)
        val enlace: TextView = v.findViewById(R.id.tvEnlace)
        val iconoEnlace: ImageView = v.findViewById(R.id.ivIconoEnlace)

        init {
            enlace.paintFlags = enlace.paintFlags or Paint.UNDERLINE_TEXT_FLAG
        }
    }
}
