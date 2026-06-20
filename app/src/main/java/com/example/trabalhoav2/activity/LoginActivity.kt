package com.example.trabalhoav2.activity

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.trabalhoav2.MainActivity
import com.example.trabalhoav2.R
import com.example.trabalhoav2.dao.UsuarioDAO
import com.example.trabalhoav2.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    private lateinit var usuarioDAO: UsuarioDAO

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        usuarioDAO = UsuarioDAO(this)

        configurarBotoes()
    }

    private fun configurarBotoes() {

        binding.btnLoginEntrar.setOnClickListener {
            realizarLogin()
        }

        binding.btnLoginNovaConta.setOnClickListener {
            val intent = Intent(this, NovoUsuarioActivity::class.java)
            startActivity(intent)
        }
    }

    private fun realizarLogin() {
        val email = binding.etLoginEmail.text.toString().trim()
        val senha = binding.etLoginSenha.text.toString().trim()

        if (email.isEmpty() || senha.isEmpty()) {
            Toast.makeText(this, getString(R.string.login_erro_campos), Toast.LENGTH_SHORT).show()
            return
        }

        val usuario = usuarioDAO.buscarPorEmailESenha(email, senha)

        if (usuario != null) {

            val permanecerConectado = binding.cbLoginConectado.isChecked

            val prefs = getSharedPreferences(MainActivity.PREFS_NAME, MODE_PRIVATE)
            prefs.edit().apply {
                putBoolean(MainActivity.PREF_LOGGED_IN, permanecerConectado)
                putString(MainActivity.PREF_USER_EMAIL, email)
                apply() // grava de forma assíncrona
            }

            Toast.makeText(this, getString(R.string.login_sucesso), Toast.LENGTH_SHORT).show()

            val intent = Intent(this, PrincipalActivity::class.java)
            startActivity(intent)
            finish() // remove a tela de login da pilha

        } else {
            Toast.makeText(this, getString(R.string.login_erro_credenciais), Toast.LENGTH_LONG).show()
        }
    }
}
