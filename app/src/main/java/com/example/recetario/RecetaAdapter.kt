package com.example.recetario

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class RecetaAdapter(private val recetas: List<Receta>) :
    RecyclerView.Adapter<RecetaAdapter.FilaViewHolder>() {

    class FilaViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtNombre: TextView = view.findViewById(R.id.txtNombreItem)
        val txtDetalle: TextView = view.findViewById(R.id.txtDetalleItem)
        val txtDificultad: TextView = view.findViewById(R.id.txtDificultaItem)
        val txtIdentificador:  TextView = view.findViewById(R.id.txtIdentificadorItem)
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
        holder.txtNombre.text = receta.nombre
        holder.txtDetalle.text = receta.detalle
        holder.txtDificultad.text = receta.dificultad
        holder.txtIdentificador.text = "${receta.identificador}"

        holder.itemView.setOnClickListener {
            val contexto = holder.itemView.context
            val intent = Intent(contexto, Detalle::class.java)
            intent.putExtra("nombre", receta.nombre)
            intent.putExtra("detalle", receta.detalle)
            intent.putExtra("dificultad", receta.dificultad)
            intent.putExtra("identificador", receta.identificador)
            contexto.startActivity(intent)
        }
    }
}