package com.example.trabalhoav2.dao

import android.content.ContentValues
import android.content.Context
import com.example.trabalhoav2.database.DatabaseHelper
import com.example.trabalhoav2.model.Cliente

class ClienteDAO(context: Context) {

    private val dbHelper = DatabaseHelper.getInstance(context)

    fun inserir(cliente: Cliente): Long {
        val db = dbHelper.writableDatabase

        val values = ContentValues().apply {
            put(DatabaseHelper.COL_CLIENTE_NOME, cliente.nome)
            put(DatabaseHelper.COL_CLIENTE_EMAIL, cliente.email)
            put(DatabaseHelper.COL_CLIENTE_TELEFONE, cliente.telefone)
            put(DatabaseHelper.COL_CLIENTE_CPF, cliente.cpf)
            put(DatabaseHelper.COL_CLIENTE_ENDERECO, cliente.endereco)
        }

        return db.insert(DatabaseHelper.TABLE_CLIENTES, null, values)
    }

    fun atualizar(cliente: Cliente): Int {
        val db = dbHelper.writableDatabase

        val values = ContentValues().apply {
            put(DatabaseHelper.COL_CLIENTE_NOME, cliente.nome)
            put(DatabaseHelper.COL_CLIENTE_EMAIL, cliente.email)
            put(DatabaseHelper.COL_CLIENTE_TELEFONE, cliente.telefone)
            put(DatabaseHelper.COL_CLIENTE_CPF, cliente.cpf)
            put(DatabaseHelper.COL_CLIENTE_ENDERECO, cliente.endereco)
        }

        return db.update(
            DatabaseHelper.TABLE_CLIENTES,
            values,
            "${DatabaseHelper.COL_CLIENTE_ID} = ?",
            arrayOf(cliente.id.toString())
        )
    }

    fun deletar(id: Long): Int {
        val db = dbHelper.writableDatabase

        return db.delete(
            DatabaseHelper.TABLE_CLIENTES,
            "${DatabaseHelper.COL_CLIENTE_ID} = ?",
            arrayOf(id.toString())
        )
    }

    fun buscarPorId(id: Long): Cliente? {
        val db = dbHelper.readableDatabase

        val cursor = db.query(
            DatabaseHelper.TABLE_CLIENTES,
            null,
            "${DatabaseHelper.COL_CLIENTE_ID} = ?",
            arrayOf(id.toString()),
            null, null, null
        )

        var cliente: Cliente? = null

        if (cursor.moveToFirst()) {
            cliente = cursorParaCliente(cursor)
        }

        cursor.close()
        return cliente
    }

    fun buscarTodos(): List<Cliente> {
        val db = dbHelper.readableDatabase
        val lista = mutableListOf<Cliente>()

        val cursor = db.query(
            DatabaseHelper.TABLE_CLIENTES,
            null, null, null, null, null,
            "${DatabaseHelper.COL_CLIENTE_NOME} ASC"
        )

        while (cursor.moveToNext()) {
            lista.add(cursorParaCliente(cursor))
        }

        cursor.close()
        return lista
    }

    private fun cursorParaCliente(cursor: android.database.Cursor): Cliente {
        return Cliente(
            id = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CLIENTE_ID)),
            nome = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CLIENTE_NOME)),
            email = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CLIENTE_EMAIL)) ?: "",
            telefone = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CLIENTE_TELEFONE)) ?: "",
            cpf = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CLIENTE_CPF)) ?: "",
            endereco = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CLIENTE_ENDERECO)) ?: ""
        )
    }
}
