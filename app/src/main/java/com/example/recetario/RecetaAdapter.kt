package com.example.recetario

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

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
        holder.chkFavorito.isEnabled = true
        holder.chkFavorito.isChecked = receta.favorita
        holder.chkFavorito.setOnCheckedChangeListener { _, isChecked ->
            val contexto = holder.itemView.context
            val uid = FirebaseAuth.getInstance().currentUser?.uid
            if (uid == null || receta.id.isEmpty()) {
                Toast.makeText(
                    contexto,
                    contexto.getString(R.string.msg_sesion_no_iniciada),
                    Toast.LENGTH_LONG
                ).show()
                val pos = holder.adapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    notifyItemChanged(pos)
                }
                return@setOnCheckedChangeListener
            }

            receta.favorita = isChecked
            holder.chkFavorito.isEnabled = false

            FirebaseFirestore.getInstance()
                .collection("usuarios")
                .document(uid)
                .collection("recetas")
                .document(receta.id)
                .update("favorita", isChecked)
                .addOnCompleteListener { tarea ->
                    val pos = holder.adapterPosition
                    val mismaReceta = pos != RecyclerView.NO_POSITION && recetas[pos].id == receta.id
                    if (mismaReceta) {
                        holder.chkFavorito.isEnabled = true
                    }
                    if (!tarea.isSuccessful) {
                        receta.favorita = !isChecked
                        if (mismaReceta) {
                            notifyItemChanged(pos)
                        }
                        Toast.makeText(
                            contexto,
                            contexto.getString(
                                R.string.msg_error_actualizar_favorita,
                                tarea.exception?.message ?: ""
                            ),
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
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
