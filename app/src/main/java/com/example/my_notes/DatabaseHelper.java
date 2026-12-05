package com.example.my_notes;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "mynotes.db";
    private static final int DB_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    // Active les clés étrangères (lien entre notes et matières)
    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    // Appelée UNE SEULE FOIS, à la première utilisation : crée les tables
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE matieres ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "nom TEXT NOT NULL UNIQUE)");

        db.execSQL("CREATE TABLE notes ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "titre TEXT NOT NULL, "
                + "contenu TEXT, "
                + "matiere_id INTEGER NOT NULL, "
                + "date TEXT, "
                + "heure TEXT, "
                + "priorite INTEGER DEFAULT 0, "
                + "favori INTEGER DEFAULT 0, "
                + "FOREIGN KEY(matiere_id) REFERENCES matieres(id))");

        // Quelques matières par défaut pour que le Spinner ne soit pas vide
        String[] matieresParDefaut = {"Mathématiques", "Informatique", "Physique", "Anglais"};
        for (String nom : matieresParDefaut) {
            ContentValues valeurs = new ContentValues();
            valeurs.put("nom", nom);
            db.insert("matieres", null, valeurs);
        }
    }

    // Appelée si on change DB_VERSION : on recrée tout (suffisant pour un projet de cours)
    @Override
    public void onUpgrade(SQLiteDatabase db, int ancienneVersion, int nouvelleVersion) {
        db.execSQL("DROP TABLE IF EXISTS notes");
        db.execSQL("DROP TABLE IF EXISTS matieres");
        onCreate(db);
    }

    // ===== Les méthodes 3b et 3c viendront ici, AVANT l'accolade finale =====

}