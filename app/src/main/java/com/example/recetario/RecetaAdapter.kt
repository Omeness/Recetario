package com.example.recetario

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class RecetaAdapter(private val recetas: List<Receta>) :
    RecyclerView.Adapter<RecetaAdapter.FilaViewHolder>() {

    class FilaViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtNombre: TextView = view.findViewById(R.id.txtNombreItem)
        val txtDetalle: TextView = view.findViewById(R.id.txtDetalleItem)
        val txtDificultad: TextView = view.findViewById(R.id.txtDificultaItem)
        val txtIdentificador: TextView = view.findViewById(R.id.txtIdentificadorItem)
        val chkFavorito: CheckBox = view.findViewById(R.id.chkFavoritoItem)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FilaViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_receta, parent, false)
        return FilaViewHolder(view)
    }

    override fun getItemCount(): Int {
        return recetas.size
    }

    override fun onBindViewHolder(holder: FilaViewHolder, position: Int) {
        val receta = recetas[position]
        val numeroLote = position + 1

        holder.txtNombre.text = receta.nombre
        holder.txtDetalle.text = receta.descripcion
        holder.txtDificultad.text = receta.dificultad
        holder.txtIdentificador.text = numeroLote.toString().padStart(3, '0')

        holder.chkFavorito.setOnCheckedChangeListener(null)
        holder.chkFavorito.isChecked = receta.favorita
        holder.chkFavorito.setOnCheckedChangeListener { _, isChecked ->
            receta.favorita = isChecked
            // TODO Paso 3: Actualizar campo "favorita" en Firestore con update().
        }

        holder.itemView.setOnClickListener {
            val contexto = holder.itemView.context
            val intent = Intent(contexto, Detalle::class.java)
            intent.putExtra("id", receta.id)
            intent.putExtra("lote", numeroLote)
            intent.putExtra("nombre", receta.nombre)
            intent.putExtra("descripcion", receta.descripcion)
            intent.putExtra("dificultad", receta.dificultad)
            intent.putExtra("categoria", receta.categoria)
            intent.putExtra("favorita", receta.favorita)
            intent.putExtra("ingredientes", ArrayList(receta.ingredientes))
            contexto.startActivity(intent)
        }
    }
}
