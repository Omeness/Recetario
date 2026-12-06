package com.example.recetario

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class IngredienteRecetaAdapter(
    private val ingredientes: List<Ingrediente>,
    private val onEliminarClick: ((Int) -> Unit)? = null
) : RecyclerView.Adapter<IngredienteRecetaAdapter.IngredienteViewHolder>() {

    class IngredienteViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtNombreIngrediente: TextView = view.findViewById(R.id.txtNombreIngredienteItem)
        val txtPesoIngrediente: TextView = view.findViewById(R.id.txtPesoIngredienteItem)
        val txtPorcentajeIngrediente: TextView = view.findViewById(R.id.txtPorcentajeIngredienteItem)
        val lineaSeparadorEliminar: View = view.findViewById(R.id.lineaSeparadorEliminar)
        val btnEliminarIngrediente: TextView = view.findViewById(R.id.btnEliminarIngredienteItem)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): IngredienteViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_ingrediente_receta, parent, false)
        return IngredienteViewHolder(view)
    }

    override fun getItemCount(): Int {
        return ingredientes.size
    }

    override fun onBindViewHolder(holder: IngredienteViewHolder, position: Int) {
        val ingrediente = ingredientes[position]
        val context = holder.itemView.context
        holder.txtNombreIngrediente.text = ingrediente.nombre
        holder.txtPesoIngrediente.text = context.getString(R.string.formato_peso_gr, formatearNumero(ingrediente.gramaje))
        holder.txtPorcentajeIngrediente.text = context.getString(R.string.formato_porcentaje, formatearNumero(ingrediente.porcentaje))

        if (onEliminarClick != null) {
            holder.lineaSeparadorEliminar.visibility = View.VISIBLE
            holder.btnEliminarIngrediente.visibility = View.VISIBLE
            holder.btnEliminarIngrediente.setOnClickListener {
                val pos = holder.adapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    onEliminarClick.invoke(pos)
                }
            }
        } else {
            holder.lineaSeparadorEliminar.visibility = View.GONE
            holder.btnEliminarIngrediente.visibility = View.GONE
            holder.btnEliminarIngrediente.setOnClickListener(null)
        }
    }

    private fun formatearNumero(valor: Double): String {
        return if (valor % 1.0 == 0.0) {
            valor.toInt().toString()
        } else {
            valor.toString()
        }
    }
}
