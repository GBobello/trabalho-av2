package com.example.trabalhoav2

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.trabalhoav2.activity.LoginActivity
import com.example.trabalhoav2.activity.PrincipalActivity

class MainActivity : AppCompatActivity() {

    companion object {
        const val PREFS_NAME = "trabalho_av2_prefs"
        const val PREF_LOGGED_IN = "logged_in"
        const val PREF_USER_EMAIL = "user_email"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        val isLoggedIn = prefs.getBoolean(PREF_LOGGED_IN, false)

        if (isLoggedIn) {
            val intent = Intent(this, PrincipalActivity::class.java)
            startActivity(intent)
        } else {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
        }

        finish()
    }
}