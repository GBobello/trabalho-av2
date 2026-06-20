package com.example.trabalhoav2.activity

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.ContactsContract
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.trabalhoav2.R
import com.example.trabalhoav2.adapter.ContatoAdapter
import com.example.trabalhoav2.databinding.ActivityContatosBinding
import com.example.trabalhoav2.model.Contato
class ContatosActivity : AppCompatActivity() {

    private lateinit var binding: ActivityContatosBinding
    private lateinit var adapter: ContatoAdapter

    private val todosContatos = mutableListOf<Contato>()

    companion object {
        private const val PERMISSION_REQUEST_CODE = 100

        const val EXTRA_CONTATO_NOME = "contato_nome"
        const val EXTRA_CONTATO_EMAIL = "contato_email"
        const val EXTRA_CONTATO_TELEFONE = "contato_telefone"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityContatosBinding.inflate(layoutInflater)
        setContentView(binding.root)

        configurarRecyclerView()
        configurarBusca()
        configurarBotoes()
        verificarPermissaoECarregar()
    }

    private fun configurarRecyclerView() {
        adapter = ContatoAdapter(mutableListOf()) { contato ->
            retornarContatoSelecionado(contato)
        }
        binding.rvContatos.layoutManager = LinearLayoutManager(this)
        binding.rvContatos.adapter = adapter
    }

    private fun configurarBusca() {
        binding.etContatosBusca.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                val filtro = s.toString().trim().lowercase()

                if (filtro.isEmpty()) {
                    adapter.atualizarLista(todosContatos)
                } else {
                    val filtrados = todosContatos.filter {
                        it.nome.lowercase().contains(filtro)
                    }
                    adapter.atualizarLista(filtrados)
                }

                atualizarEstadoVazio()
            }
        })
    }

    private fun configurarBotoes() {
        binding.btnContatosVoltar.setOnClickListener {
            finish()
        }
    }


    private fun verificarPermissaoECarregar() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS)
            == PackageManager.PERMISSION_GRANTED
        ) {
            carregarContatos()
        } else {
            if (ActivityCompat.shouldShowRequestPermissionRationale(
                    this, Manifest.permission.READ_CONTACTS
                )
            ) {
                AlertDialog.Builder(this)
                    .setTitle(getString(R.string.contatos_permissao_titulo))
                    .setMessage(getString(R.string.contatos_permissao_mensagem))
                    .setPositiveButton(getString(R.string.btn_confirmar)) { _, _ ->
                        solicitarPermissao()
                    }
                    .setNegativeButton(getString(R.string.btn_cancelar)) { _, _ ->
                        finish()
                    }
                    .show()
            } else {
                solicitarPermissao()
            }
        }
    }

    private fun solicitarPermissao() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.READ_CONTACTS),
            PERMISSION_REQUEST_CODE
        )
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                carregarContatos()
            } else {
                Toast.makeText(
                    this,
                    getString(R.string.contatos_permissao_negada),
                    Toast.LENGTH_LONG
                ).show()
                finish()
            }
        }
    }

    private fun carregarContatos() {
        binding.pbContatos.visibility = View.VISIBLE
        todosContatos.clear()

        val cursor = contentResolver.query(
            ContactsContract.Contacts.CONTENT_URI,
            null,
            null,
            null,
            ContactsContract.Contacts.DISPLAY_NAME + " ASC"
        )

        cursor?.use {
            while (it.moveToNext()) {
                val id = it.getLong(
                    it.getColumnIndexOrThrow(ContactsContract.Contacts._ID)
                )
                val nome = it.getString(
                    it.getColumnIndexOrThrow(ContactsContract.Contacts.DISPLAY_NAME)
                ) ?: ""

                val email = buscarEmailDoContato(id)

                val telefone = buscarTelefoneDoContato(id)

                todosContatos.add(Contato(id, nome, email, telefone))
            }
        }

        adapter.atualizarLista(todosContatos)
        binding.pbContatos.visibility = View.GONE
        atualizarEstadoVazio()
    }

    private fun buscarEmailDoContato(contactId: Long): String {
        val emailCursor = contentResolver.query(
            ContactsContract.CommonDataKinds.Email.CONTENT_URI,
            arrayOf(ContactsContract.CommonDataKinds.Email.ADDRESS),
            "${ContactsContract.CommonDataKinds.Email.CONTACT_ID} = ?",
            arrayOf(contactId.toString()),
            null
        )

        var email = ""
        emailCursor?.use {
            if (it.moveToFirst()) {
                email = it.getString(
                    it.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Email.ADDRESS)
                ) ?: ""
            }
        }
        return email
    }

    private fun buscarTelefoneDoContato(contactId: Long): String {
        val phoneCursor = contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER),
            "${ContactsContract.CommonDataKinds.Phone.CONTACT_ID} = ?",
            arrayOf(contactId.toString()),
            null
        )

        var telefone = ""
        phoneCursor?.use {
            if (it.moveToFirst()) {
                telefone = it.getString(
                    it.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER)
                ) ?: ""
            }
        }
        return telefone
    }

    private fun retornarContatoSelecionado(contato: Contato) {
        val resultIntent = Intent().apply {
            putExtra(EXTRA_CONTATO_NOME, contato.nome)
            putExtra(EXTRA_CONTATO_EMAIL, contato.email)
            putExtra(EXTRA_CONTATO_TELEFONE, contato.telefone)
        }
        setResult(RESULT_OK, resultIntent)
        finish()
    }

    private fun atualizarEstadoVazio() {
        if (adapter.itemCount == 0) {
            binding.tvContatosVazio.visibility = View.VISIBLE
            binding.rvContatos.visibility = View.GONE
        } else {
            binding.tvContatosVazio.visibility = View.GONE
            binding.rvContatos.visibility = View.VISIBLE
        }
    }
}
