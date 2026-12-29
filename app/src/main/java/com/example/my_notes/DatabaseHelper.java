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

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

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

        String[] matieresParDefaut = {"Mathématiques", "Informatique", "Physique", "Anglais"};
        for (String nom : matieresParDefaut) {
            ContentValues valeurs = new ContentValues();
            valeurs.put("nom", nom);
            db.insert("matieres", null, valeurs);
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int ancienneVersion, int nouvelleVersion) {
        db.execSQL("DROP TABLE IF EXISTS notes");
        db.execSQL("DROP TABLE IF EXISTS matieres");
        onCreate(db);
    }

    private ContentValues versValeurs(Note note) {
        ContentValues valeurs = new ContentValues();
        valeurs.put("titre", note.getTitre());
        valeurs.put("contenu", note.getContenu());
        valeurs.put("matiere_id", note.getMatiereId());
        valeurs.put("date", note.getDate());
        valeurs.put("heure", note.getHeure());
        valeurs.put("priorite", note.getPriorite());
        valeurs.put("favori", note.isFavori() ? 1 : 0);
        return valeurs;
    }

    public long insererNote(Note note) {
        SQLiteDatabase db = getWritableDatabase();
        return db.insert("notes", null, versValeurs(note));
    }

    public int modifierNote(Note note) {
        SQLiteDatabase db = getWritableDatabase();
        return db.update("notes", versValeurs(note),
                "id = ?", new String[]{String.valueOf(note.getId())});
    }

    public int supprimerNote(long id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete("notes", "id = ?", new String[]{String.valueOf(id)});
    }

    public int supprimerToutesLesNotes() {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete("notes", null, null);
    }

    public static final String TRI_DATE = "date";
    public static final String TRI_TITRE = "titre";
    public static final String TRI_FAVORI = "favori";

    private static final String SELECT_NOTES =
            "SELECT n.*, m.nom AS matiere_nom FROM notes n "
                    + "JOIN matieres m ON m.id = n.matiere_id ";

    private Note curseurVersNote(Cursor c) {
        Note note = new Note();
        note.setId(c.getLong(c.getColumnIndexOrThrow("id")));
        note.setTitre(c.getString(c.getColumnIndexOrThrow("titre")));
        note.setContenu(c.getString(c.getColumnIndexOrThrow("contenu")));
        note.setMatiereId(c.getLong(c.getColumnIndexOrThrow("matiere_id")));
        note.setMatiereNom(c.getString(c.getColumnIndexOrThrow("matiere_nom")));
        note.setDate(c.getString(c.getColumnIndexOrThrow("date")));
        note.setHeure(c.getString(c.getColumnIndexOrThrow("heure")));
        note.setPriorite(c.getInt(c.getColumnIndexOrThrow("priorite")));
        note.setFavori(c.getInt(c.getColumnIndexOrThrow("favori")) == 1);
        return note;
    }

    public List<Note> getNotes(String recherche, long matiereId, String tri) {
        String ordre;
        if (TRI_TITRE.equals(tri)) {
            ordre = "n.titre COLLATE NOCASE ASC";
        } else if (TRI_FAVORI.equals(tri)) {
            ordre = "n.favori DESC, n.date DESC";
        } else {
            ordre = "n.date DESC";
        }

        StringBuilder sql = new StringBuilder(SELECT_NOTES);
        sql.append("WHERE n.titre LIKE ? ");
        List<String> arguments = new ArrayList<>();
        arguments.add("%" + recherche + "%");

        if (matiereId > 0) {
            sql.append("AND n.matiere_id = ? ");
            arguments.add(String.valueOf(matiereId));
        }
        sql.append("ORDER BY ").append(ordre);

        List<Note> notes = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery(sql.toString(), arguments.toArray(new String[0]))) {
            while (c.moveToNext()) {
                notes.add(curseurVersNote(c));
            }
        }
        return notes;
    }

    public Note getNoteParId(long id) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery(SELECT_NOTES + "WHERE n.id = ?",
                new String[]{String.valueOf(id)})) {
            if (c.moveToFirst()) {
                return curseurVersNote(c);
            }
        }
        return null;
    }

    public List<Matiere> getMatieres() {
        List<Matiere> matieres = new ArrayList<>();
        String sql = "SELECT m.id, m.nom, COUNT(n.id) AS nb "
                + "FROM matieres m "
                + "LEFT JOIN notes n ON n.matiere_id = m.id "
                + "GROUP BY m.id, m.nom "
                + "ORDER BY m.nom COLLATE NOCASE";

        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery(sql, null)) {
            while (c.moveToNext()) {
                matieres.add(new Matiere(
                        c.getLong(0),
                        c.getString(1),
                        c.getInt(2)));
            }
        }
        return matieres;
    }

    public long insererMatiere(String nom) {
        ContentValues valeurs = new ContentValues();
        valeurs.put("nom", nom);
        return getWritableDatabase().insert("matieres", null, valeurs);
    }

    public void supprimerMatiere(long id) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete("notes", "matiere_id = ?", new String[]{String.valueOf(id)});
            db.delete("matieres", "id = ?", new String[]{String.valueOf(id)});
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

}