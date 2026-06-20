package com.example.trabalhoav2.dao

import android.content.ContentValues
import android.content.Context
import com.example.trabalhoav2.database.DatabaseHelper
import com.example.trabalhoav2.model.Usuario

class UsuarioDAO(context: Context) {

    private val dbHelper = DatabaseHelper.getInstance(context)


    fun inserir(usuario: Usuario): Long {
        val db = dbHelper.writableDatabase

        val values = ContentValues().apply {
            put(DatabaseHelper.COL_USUARIO_NOME, usuario.nome)
            put(DatabaseHelper.COL_USUARIO_EMAIL, usuario.email)
            put(DatabaseHelper.COL_USUARIO_SENHA, usuario.senha)
        }

        return db.insert(DatabaseHelper.TABLE_USUARIOS, null, values)
    }


    fun buscarPorEmailESenha(email: String, senha: String): Usuario? {
        val db = dbHelper.readableDatabase

        val cursor = db.query(
            DatabaseHelper.TABLE_USUARIOS,
            null,
            "${DatabaseHelper.COL_USUARIO_EMAIL} = ? AND ${DatabaseHelper.COL_USUARIO_SENHA} = ?",
            arrayOf(email, senha),
            null, null, null
        )

        var usuario: Usuario? = null

        if (cursor.moveToFirst()) {
            usuario = Usuario(
                id = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USUARIO_ID)),
                nome = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USUARIO_NOME)),
                email = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USUARIO_EMAIL)),
                senha = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USUARIO_SENHA))
            )
        }

        cursor.close()
        return usuario
    }

    fun buscarTodos(): List<Usuario> {
        val db = dbHelper.readableDatabase
        val lista = mutableListOf<Usuario>()

        val cursor = db.query(
            DatabaseHelper.TABLE_USUARIOS,
            null, null, null, null, null,
            "${DatabaseHelper.COL_USUARIO_NOME} ASC"
        )

        while (cursor.moveToNext()) {
            val usuario = Usuario(
                id = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USUARIO_ID)),
                nome = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USUARIO_NOME)),
                email = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USUARIO_EMAIL)),
                senha = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USUARIO_SENHA))
            )
            lista.add(usuario)
        }

        cursor.close()
        return lista
    }


    fun emailExiste(email: String): Boolean {
        val db = dbHelper.readableDatabase

        val cursor = db.query(
            DatabaseHelper.TABLE_USUARIOS,
            arrayOf(DatabaseHelper.COL_USUARIO_ID),
            "${DatabaseHelper.COL_USUARIO_EMAIL} = ?",
            arrayOf(email),
            null, null, null
        )

        val existe = cursor.count > 0
        cursor.close()
        return existe
    }
}
