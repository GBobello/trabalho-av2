package com.example.trabalhoav2.activity

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.trabalhoav2.R
import com.example.trabalhoav2.dao.ClienteDAO
import com.example.trabalhoav2.databinding.ActivityClienteFormBinding
import com.example.trabalhoav2.model.Cliente
class ClienteFormActivity : AppCompatActivity() {

    private lateinit var binding: ActivityClienteFormBinding
    private lateinit var clienteDAO: ClienteDAO

    private var clienteId: Long = 0

    companion object {
        const val EXTRA_CLIENTE_ID = "cliente_id"

        private const val REQUEST_CODE_CONTATOS = 2001
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityClienteFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        clienteDAO = ClienteDAO(this)

        clienteId = intent.getLongExtra(EXTRA_CLIENTE_ID, 0)

        if (clienteId > 0) {
            configurarModoEditar()
        } else {
            configurarModoCriar()
        }

        configurarBotoes()
    }

    private fun configurarModoCriar() {
        binding.tvClienteFormTitulo.text = getString(R.string.cliente_form_titulo_novo)
    }

    private fun configurarModoEditar() {
        binding.tvClienteFormTitulo.text = getString(R.string.cliente_form_titulo_editar)

        val cliente = clienteDAO.buscarPorId(clienteId)

        if (cliente != null) {
            binding.etClienteFormNome.setText(cliente.nome)
            binding.etClienteFormEmail.setText(cliente.email)
            binding.etClienteFormTelefone.setText(cliente.telefone)
            binding.etClienteFormCpf.setText(cliente.cpf)
            binding.etClienteFormEndereco.setText(cliente.endereco)
        } else {
            Toast.makeText(this, "Cliente não encontrado", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun configurarBotoes() {
        binding.btnClienteFormVoltar.setOnClickListener {
            finish()
        }

        binding.btnClienteFormContatos.setOnClickListener {
            @Suppress("DEPRECATION")
            startActivityForResult(
                Intent(this, ContatosActivity::class.java),
                REQUEST_CODE_CONTATOS
            )
        }

        binding.btnClienteFormSalvar.setOnClickListener {
            salvarCliente()
        }
    }

    private fun salvarCliente() {
        val nome = binding.etClienteFormNome.text.toString().trim()
        val email = binding.etClienteFormEmail.text.toString().trim()
        val telefone = binding.etClienteFormTelefone.text.toString().trim()
        val cpf = binding.etClienteFormCpf.text.toString().trim()
        val endereco = binding.etClienteFormEndereco.text.toString().trim()

        if (nome.isEmpty()) {
            Toast.makeText(this, getString(R.string.cliente_form_erro_nome), Toast.LENGTH_SHORT).show()
            return
        }

        val cliente = Cliente(
            id = clienteId,
            nome = nome,
            email = email,
            telefone = telefone,
            cpf = cpf,
            endereco = endereco
        )

        if (clienteId > 0) {
            clienteDAO.atualizar(cliente)
            Toast.makeText(this, getString(R.string.cliente_form_sucesso_atualizar), Toast.LENGTH_SHORT).show()
        } else {
            clienteDAO.inserir(cliente)
            Toast.makeText(this, getString(R.string.cliente_form_sucesso_inserir), Toast.LENGTH_SHORT).show()
        }

        setResult(RESULT_OK)
        finish()
    }

    @Suppress("DEPRECATION")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == REQUEST_CODE_CONTATOS && resultCode == RESULT_OK && data != null) {
            val nome = data.getStringExtra(ContatosActivity.EXTRA_CONTATO_NOME)
            val email = data.getStringExtra(ContatosActivity.EXTRA_CONTATO_EMAIL)
            val telefone = data.getStringExtra(ContatosActivity.EXTRA_CONTATO_TELEFONE)

            if (!nome.isNullOrEmpty()) {
                binding.etClienteFormNome.setText(nome)
            }
            if (!email.isNullOrEmpty()) {
                binding.etClienteFormEmail.setText(email)
            }
            if (!telefone.isNullOrEmpty()) {
                binding.etClienteFormTelefone.setText(telefone)
            }
        }
    }
}
