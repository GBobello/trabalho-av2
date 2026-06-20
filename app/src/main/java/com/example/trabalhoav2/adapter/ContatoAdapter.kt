package com.example.trabalhoav2.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.trabalhoav2.R
import com.example.trabalhoav2.model.Contato

class ContatoAdapter(
    private var contatos: MutableList<Contato>,
    private val onItemClick: (Contato) -> Unit
) : RecyclerView.Adapter<ContatoAdapter.ContatoViewHolder>() {


    inner class ContatoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvInicial: TextView = itemView.findViewById(R.id.tvContatoInicial)
        val tvNome: TextView = itemView.findViewById(R.id.tvContatoNome)
        val tvEmail: TextView = itemView.findViewById(R.id.tvContatoEmail)
        val tvTelefone: TextView = itemView.findViewById(R.id.tvContatoTelefone)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContatoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_contato, parent, false)
        return ContatoViewHolder(view)
    }

    override fun onBindViewHolder(holder: ContatoViewHolder, position: Int) {
        val contato = contatos[position]

        holder.tvInicial.text = if (contato.nome.isNotEmpty()) {
            contato.nome.first().uppercase()
        } else {
            "?"
        }

        holder.tvNome.text = contato.nome

        holder.tvEmail.text = contato.email.ifEmpty {
            holder.itemView.context.getString(R.string.contatos_sem_email)
        }

        holder.tvTelefone.text = contato.telefone.ifEmpty {
            holder.itemView.context.getString(R.string.contatos_sem_telefone)
        }

        holder.itemView.setOnClickListener {
            onItemClick(contato)
        }
    }

    override fun getItemCount(): Int = contatos.size

    fun atualizarLista(novaLista: List<Contato>) {
        contatos.clear()
        contatos.addAll(novaLista)
        notifyDataSetChanged()
    }
}
