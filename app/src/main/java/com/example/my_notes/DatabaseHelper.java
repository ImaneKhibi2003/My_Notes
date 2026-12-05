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

    // ===== 3b : AJOUTER / MODIFIER / SUPPRIMER =====

    // Transforme une Note en "valeurs" que SQLite comprend
    private ContentValues versValeurs(Note note) {
        ContentValues valeurs = new ContentValues();
        valeurs.put("titre", note.getTitre());
        valeurs.put("contenu", note.getContenu());
        valeurs.put("matiere_id", note.getMatiereId());
        valeurs.put("date", note.getDate());
        valeurs.put("heure", note.getHeure());
        valeurs.put("priorite", note.getPriorite());
        valeurs.put("favori", note.isFavori() ? 1 : 0);   // SQLite n'a pas de boolean
        return valeurs;
    }

    // Ajoute une note. Retourne l'id créé (ou -1 en cas d'erreur)
    public long insererNote(Note note) {
        SQLiteDatabase db = getWritableDatabase();
        return db.insert("notes", null, versValeurs(note));
    }

    // Modifie une note existante (retrouvée grâce à son id)
    public int modifierNote(Note note) {
        SQLiteDatabase db = getWritableDatabase();
        return db.update("notes", versValeurs(note),
                "id = ?", new String[]{String.valueOf(note.getId())});
    }

    // Supprime une note grâce à son id
    public int supprimerNote(long id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete("notes", "id = ?", new String[]{String.valueOf(id)});
    }

    // Supprime toutes les notes (pour l'option du Profil)
    public int supprimerToutesLesNotes() {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete("notes", null, null);
    }

    // ===== 3c-1 : LIRE LES NOTES =====

    // Les 3 façons de trier (on les réutilisera dans l'écran Accueil)
    public static final String TRI_DATE = "date";
    public static final String TRI_TITRE = "titre";
    public static final String TRI_FAVORI = "favori";

    // Début commun des requêtes : la note + le nom de sa matière
    private static final String SELECT_NOTES =
            "SELECT n.*, m.nom AS matiere_nom FROM notes n "
                    + "JOIN matieres m ON m.id = n.matiere_id ";

    // Transforme la ligne courante du Cursor en objet Note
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

    // Retourne la liste des notes.
    //  - recherche : texte à chercher dans le titre ("" = tout)
    //  - matiereId : 0 = toutes les matières, sinon une seule matière
    //  - tri : TRI_DATE, TRI_TITRE ou TRI_FAVORI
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

    // Retourne UNE note grâce à son id (ou null si elle n'existe pas)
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

    // ===== 3c-2 : LIRE LES MATIERES =====

    // Retourne toutes les matières, chacune avec son nombre de notes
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
                        c.getLong(0),     // id
                        c.getString(1),   // nom
                        c.getInt(2)));    // nombre de notes
            }
        }
        return matieres;
    }

    public long insererMatiere(String nom) {
        ContentValues valeurs = new ContentValues();
        valeurs.put("nom", nom);
        return getWritableDatabase().insert("matieres", null, valeurs);
    }

    // Supprime une matière ET ses notes (sinon la clé étrangère bloquerait la suppression)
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