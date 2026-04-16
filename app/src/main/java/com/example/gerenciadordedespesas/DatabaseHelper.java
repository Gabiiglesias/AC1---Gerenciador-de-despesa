package com.example.gerenciadordedespesas;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String NOME_BANCO = "despesas.db";
    private static final int VERSAO = 1;
    private static final String TABELA = "despesas";

    private static final String COL_ID = "id";
    private static final String COL_DESCRICAO = "descricao";
    private static final String COL_CATEGORIA = "categoria";
    private static final String COL_VALOR = "valor";
    private static final String COL_DATA = "data";
    private static final String COL_FORMA_PAGAMENTO = "forma_pagamento";
    private static final String COL_PAGA = "paga";

    public DatabaseHelper(Context context) {
        super(context, NOME_BANCO, null, VERSAO);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE " + TABELA + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_DESCRICAO + " TEXT NOT NULL, "
                + COL_CATEGORIA + " TEXT NOT NULL, "
                + COL_VALOR + " REAL NOT NULL, "
                + COL_DATA + " TEXT NOT NULL, "
                + COL_FORMA_PAGAMENTO + " TEXT NOT NULL, "
                + COL_PAGA + " INTEGER NOT NULL)";
        db.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABELA);
        onCreate(db);
    }

    public long inserir(Despesa despesa) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_DESCRICAO, despesa.getDescricao());
        values.put(COL_CATEGORIA, despesa.getCategoria());
        values.put(COL_VALOR, despesa.getValor());
        values.put(COL_DATA, despesa.getData());
        values.put(COL_FORMA_PAGAMENTO, despesa.getFormaPagamento());
        values.put(COL_PAGA, despesa.isPaga() ? 1 : 0);
        long id = db.insert(TABELA, null, values);
        db.close();
        return id;
    }

    public int atualizar(Despesa despesa) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_DESCRICAO, despesa.getDescricao());
        values.put(COL_CATEGORIA, despesa.getCategoria());
        values.put(COL_VALOR, despesa.getValor());
        values.put(COL_DATA, despesa.getData());
        values.put(COL_FORMA_PAGAMENTO, despesa.getFormaPagamento());
        values.put(COL_PAGA, despesa.isPaga() ? 1 : 0);
        int linhas = db.update(TABELA, values, COL_ID + "=?", new String[]{String.valueOf(despesa.getId())});
        db.close();
        return linhas;
    }

    public void excluir(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABELA, COL_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
    }

    public List<Despesa> listarTodas() {
        List<Despesa> lista = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABELA, null);
        if (cursor.moveToFirst()) {
            do {
                lista.add(cursorParaDespesa(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return lista;
    }

    public List<Despesa> listarPorCategoria(String categoria) {
        List<Despesa> lista = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABELA + " WHERE " + COL_CATEGORIA + "=?", new String[]{categoria});
        if (cursor.moveToFirst()) {
            do {
                lista.add(cursorParaDespesa(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return lista;
    }

    private Despesa cursorParaDespesa(Cursor cursor) {
        int id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID));
        String descricao = cursor.getString(cursor.getColumnIndexOrThrow(COL_DESCRICAO));
        String categoria = cursor.getString(cursor.getColumnIndexOrThrow(COL_CATEGORIA));
        double valor = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_VALOR));
        String data = cursor.getString(cursor.getColumnIndexOrThrow(COL_DATA));
        String formaPagamento = cursor.getString(cursor.getColumnIndexOrThrow(COL_FORMA_PAGAMENTO));
        boolean paga = cursor.getInt(cursor.getColumnIndexOrThrow(COL_PAGA)) == 1;
        return new Despesa(id, descricao, categoria, valor, data, formaPagamento, paga);
    }
}