package com.example.trabalhoav2.database

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper private constructor(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {

        private const val DATABASE_NAME = "trabalho_av2.db"
        private const val DATABASE_VERSION = 1

        const val TABLE_USUARIOS = "usuarios"
        const val COL_USUARIO_ID = "id"
        const val COL_USUARIO_NOME = "nome"
        const val COL_USUARIO_EMAIL = "email"
        const val COL_USUARIO_SENHA = "senha"

        const val TABLE_CLIENTES = "clientes"
        const val COL_CLIENTE_ID = "id"
        const val COL_CLIENTE_NOME = "nome"
        const val COL_CLIENTE_EMAIL = "email"
        const val COL_CLIENTE_TELEFONE = "telefone"
        const val COL_CLIENTE_CPF = "cpf"
        const val COL_CLIENTE_ENDERECO = "endereco"

        private const val SQL_CREATE_USUARIOS = """
            CREATE TABLE $TABLE_USUARIOS (
                $COL_USUARIO_ID     INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_USUARIO_NOME   TEXT NOT NULL,
                $COL_USUARIO_EMAIL  TEXT NOT NULL UNIQUE,
                $COL_USUARIO_SENHA  TEXT NOT NULL
            )
        """

        private const val SQL_CREATE_CLIENTES = """
            CREATE TABLE $TABLE_CLIENTES (
                $COL_CLIENTE_ID        INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_CLIENTE_NOME      TEXT NOT NULL,
                $COL_CLIENTE_EMAIL     TEXT,
                $COL_CLIENTE_TELEFONE  TEXT,
                $COL_CLIENTE_CPF       TEXT,
                $COL_CLIENTE_ENDERECO  TEXT
            )
        """

        @Volatile
        private var instance: DatabaseHelper? = null

        fun getInstance(context: Context): DatabaseHelper {
            return instance ?: synchronized(this) {
                instance ?: DatabaseHelper(context.applicationContext).also {
                    instance = it
                }
            }
        }
    }


    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(SQL_CREATE_USUARIOS)
        db.execSQL(SQL_CREATE_CLIENTES)
    }


    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USUARIOS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_CLIENTES")
        onCreate(db)
    }
}
