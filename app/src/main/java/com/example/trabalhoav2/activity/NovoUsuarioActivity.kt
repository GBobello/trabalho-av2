package com.example.trabalhoav2.activity

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.trabalhoav2.R
import com.example.trabalhoav2.dao.UsuarioDAO
import com.example.trabalhoav2.databinding.ActivityNovoUsuarioBinding
import com.example.trabalhoav2.model.Usuario
class NovoUsuarioActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNovoUsuarioBinding

    private lateinit var usuarioDAO: UsuarioDAO

    companion object {
        const val REQUEST_CODE_CONTATOS = 1001
        const val EXTRA_CONTATO_NOME = "contato_nome"
        const val EXTRA_CONTATO_EMAIL = "contato_email"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityNovoUsuarioBinding.inflate(layoutInflater)
        setContentView(binding.root)

        usuarioDAO = UsuarioDAO(this)

        configurarBotoes()
    }


    private fun configurarBotoes() {

        binding.btnNovoUsuarioVoltar.setOnClickListener {
            finish()
        }

        binding.btnNovoUsuarioContatos.setOnClickListener {
            @Suppress("DEPRECATION")
            startActivityForResult(
                Intent(this, ContatosActivity::class.java),
                REQUEST_CODE_CONTATOS
            )
        }

        binding.btnNovoUsuarioCadastrar.setOnClickListener {
            realizarCadastro()
        }
    }

    private fun realizarCadastro() {
        val nome = binding.etNovoUsuarioNome.text.toString().trim()
        val email = binding.etNovoUsuarioEmail.text.toString().trim()
        val senha = binding.etNovoUsuarioSenha.text.toString().trim()
        val confirmarSenha = binding.etNovoUsuarioConfirmarSenha.text.toString().trim()

        if (nome.isEmpty() || email.isEmpty() || senha.isEmpty() || confirmarSenha.isEmpty()) {
            Toast.makeText(this, getString(R.string.novo_usuario_erro_campos), Toast.LENGTH_SHORT).show()
            return
        }

        if (senha != confirmarSenha) {
            Toast.makeText(this, getString(R.string.novo_usuario_erro_senhas), Toast.LENGTH_SHORT).show()
            return
        }

        if (usuarioDAO.emailExiste(email)) {
            Toast.makeText(this, getString(R.string.novo_usuario_erro_email_existe), Toast.LENGTH_LONG).show()
            return
        }

        val novoUsuario = Usuario(
            nome = nome,
            email = email,
            senha = senha
        )

        val resultado = usuarioDAO.inserir(novoUsuario)

        if (resultado > 0) {
            Toast.makeText(this, getString(R.string.novo_usuario_sucesso), Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, "Erro ao cadastrar. Tente novamente.", Toast.LENGTH_SHORT).show()
        }
    }

    @Suppress("DEPRECATION")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == REQUEST_CODE_CONTATOS && resultCode == RESULT_OK && data != null) {
            val nome = data.getStringExtra(ContatosActivity.EXTRA_CONTATO_NOME)
            val email = data.getStringExtra(ContatosActivity.EXTRA_CONTATO_EMAIL)

            if (!nome.isNullOrEmpty()) {
                binding.etNovoUsuarioNome.setText(nome)
            }
            if (!email.isNullOrEmpty()) {
                binding.etNovoUsuarioEmail.setText(email)
            }
        }
    }
}
