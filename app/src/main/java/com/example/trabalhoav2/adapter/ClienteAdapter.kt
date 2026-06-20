package com.example.trabalhoav2.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.trabalhoav2.R
import com.example.trabalhoav2.model.Cliente

class ClienteAdapter(
    private var clientes: MutableList<Cliente>,
    private val onItemClick: (Cliente) -> Unit,
    private val onDeleteClick: (Cliente) -> Unit
) : RecyclerView.Adapter<ClienteAdapter.ClienteViewHolder>() {


    inner class ClienteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvInicial: TextView = itemView.findViewById(R.id.tvClienteInicial)
        val tvNome: TextView = itemView.findViewById(R.id.tvClienteNome)
        val tvEmail: TextView = itemView.findViewById(R.id.tvClienteEmail)
        val tvTelefone: TextView = itemView.findViewById(R.id.tvClienteTelefone)
        val btnDeletar: ImageButton = itemView.findViewById(R.id.btnClienteDeletar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ClienteViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cliente, parent, false)
        return ClienteViewHolder(view)
    }

    override fun onBindViewHolder(holder: ClienteViewHolder, position: Int) {
        val cliente = clientes[position]

        holder.tvInicial.text = if (cliente.nome.isNotEmpty()) {
            cliente.nome.first().uppercase()
        } else {
            "?"
        }

        holder.tvNome.text = cliente.nome
        holder.tvEmail.text = cliente.email.ifEmpty { "Sem e-mail" }
        holder.tvTelefone.text = cliente.telefone.ifEmpty { "Sem telefone" }

        holder.itemView.setOnClickListener {
            onItemClick(cliente)
        }

        holder.btnDeletar.setOnClickListener {
            onDeleteClick(cliente)
        }
    }

    override fun getItemCount(): Int = clientes.size

    fun atualizarLista(novaLista: List<Cliente>) {
        clientes.clear()
        clientes.addAll(novaLista)
        notifyDataSetChanged()
    }
}
