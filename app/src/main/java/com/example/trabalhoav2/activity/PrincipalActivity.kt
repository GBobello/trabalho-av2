package com.example.trabalhoav2.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.trabalhoav2.MainActivity
import com.example.trabalhoav2.R
import com.example.trabalhoav2.adapter.ClienteAdapter
import com.example.trabalhoav2.dao.ClienteDAO
import com.example.trabalhoav2.databinding.ActivityPrincipalBinding
import com.example.trabalhoav2.model.Cliente

class PrincipalActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPrincipalBinding
    private lateinit var clienteDAO: ClienteDAO
    private lateinit var adapter: ClienteAdapter

    companion object {
        private const val REQUEST_CODE_CLIENTE_FORM = 3001
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPrincipalBinding.inflate(layoutInflater)
        setContentView(binding.root)

        clienteDAO = ClienteDAO(this)

        configurarRecyclerView()
        configurarBotoes()
    }

    override fun onResume() {
        super.onResume()
        carregarClientes()
    }

    private fun configurarRecyclerView() {
        adapter = ClienteAdapter(
            clientes = mutableListOf(),

            onItemClick = { cliente ->
                abrirFormularioEditar(cliente)
            },

            onDeleteClick = { cliente ->
                confirmarExclusao(cliente)
            }
        )

        binding.rvClientes.layoutManager = LinearLayoutManager(this)
        binding.rvClientes.adapter = adapter
    }

    private fun configurarBotoes() {
        binding.fabAdicionarCliente.setOnClickListener {
            abrirFormularioCriar()
        }

        binding.btnPrincipalSair.setOnClickListener {
            realizarLogout()
        }
    }

    private fun carregarClientes() {
        val clientes = clienteDAO.buscarTodos()
        adapter.atualizarLista(clientes)
        atualizarEstadoVazio()
    }


    @Suppress("DEPRECATION")
    private fun abrirFormularioCriar() {
        val intent = Intent(this, ClienteFormActivity::class.java)
        startActivityForResult(intent, REQUEST_CODE_CLIENTE_FORM)
    }

    @Suppress("DEPRECATION")
    private fun abrirFormularioEditar(cliente: Cliente) {
        val intent = Intent(this, ClienteFormActivity::class.java).apply {
            putExtra(ClienteFormActivity.EXTRA_CLIENTE_ID, cliente.id)
        }
        startActivityForResult(intent, REQUEST_CODE_CLIENTE_FORM)
    }

    private fun confirmarExclusao(cliente: Cliente) {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.principal_confirmar_exclusao_titulo))
            .setMessage(String.format(getString(R.string.principal_confirmar_exclusao_msg), cliente.nome))
            .setPositiveButton(getString(R.string.btn_confirmar)) { _, _ ->
                deletarCliente(cliente)
            }
            .setNegativeButton(getString(R.string.btn_cancelar), null)
            .show()
    }


    private fun deletarCliente(cliente: Cliente) {
        clienteDAO.deletar(cliente.id)
        carregarClientes()
        android.widget.Toast.makeText(
            this,
            getString(R.string.principal_cliente_deletado),
            android.widget.Toast.LENGTH_SHORT
        ).show()
    }

    private fun realizarLogout() {
        val prefs = getSharedPreferences(MainActivity.PREFS_NAME, MODE_PRIVATE)
        prefs.edit().apply {
            putBoolean(MainActivity.PREF_LOGGED_IN, false)
            remove(MainActivity.PREF_USER_EMAIL)
            apply()
        }

        val intent = Intent(this, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }

    private fun atualizarEstadoVazio() {
        if (adapter.itemCount == 0) {
            binding.tvListaVazia.visibility = View.VISIBLE
            binding.rvClientes.visibility = View.GONE
        } else {
            binding.tvListaVazia.visibility = View.GONE
            binding.rvClientes.visibility = View.VISIBLE
        }
    }


    @Suppress("DEPRECATION")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == REQUEST_CODE_CLIENTE_FORM && resultCode == RESULT_OK) {
            carregarClientes()
        }
    }
}
