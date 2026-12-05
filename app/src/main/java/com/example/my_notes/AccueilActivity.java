package com.example.my_notes;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class AccueilActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private NoteAdapter adapter;

    // Filtres actuels de la liste (on les utilisera aux étapes 8 et 10)
    private String recherche = "";
    private long matiereId = 0;                    // 0 = toutes les matières
    private String tri = DatabaseHelper.TRI_DATE;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_accueil);

        // Évite que le contenu passe sous la barre d'état et la barre de navigation
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, windowInsets) -> {
            Insets systemBars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return windowInsets;
        });

        // La Toolbar devient la barre de l'activité
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        db = new DatabaseHelper(this);

        // La liste : adapter vide au départ, rempli dans chargerNotes()
        ListView lvNotes = findViewById(R.id.lvNotes);
        TextView tvVide = findViewById(R.id.tvVide);
        adapter = new NoteAdapter(this, new ArrayList<>());
        lvNotes.setAdapter(adapter);
        lvNotes.setEmptyView(tvVide);   // affiché automatiquement si la liste est vide

        // Clic sur une note : l'écran Détail sera relié plus tard
        lvNotes.setOnItemClickListener((parent, view, position, id) -> {
            Note note = adapter.getItem(position);
            if (note != null) {
                Toast.makeText(this, "Détail de : " + note.getTitre(), Toast.LENGTH_SHORT).show();
            }
        });

        // Bouton d'ajout : l'écran d'ajout sera relié plus tard
        Button btnAjouter = findViewById(R.id.btnAjouter);
        btnAjouter.setOnClickListener(v ->
                Toast.makeText(this, "Le formulaire d'ajout arrive bientôt", Toast.LENGTH_SHORT).show());

        insererNotesDeTest();   // TEMPORAIRE : à supprimer quand l'écran d'ajout marchera
    }

    // Recharge la liste chaque fois que l'écran redevient visible
    @Override
    protected void onResume() {
        super.onResume();
        chargerNotes();
    }

    // Lit la base de données et met à jour la liste
    private void chargerNotes() {
        adapter.remplacer(db.getNotes(recherche, matiereId, tri));
    }

    // ===== TEMPORAIRE : 3 notes pour tester l'affichage =====
    private void insererNotesDeTest() {
        if (!db.getNotes("", 0, DatabaseHelper.TRI_DATE).isEmpty()) {
            return;   // il y a déjà des notes, on n'ajoute rien
        }
        ajouterNoteDeTest("Cours de Java", "Les classes et les objets", 2, "2026-12-05", "10:30", true);
        ajouterNoteDeTest("Exercices d'analyse", "Limites et dérivées", 1, "2026-12-03", "14:00", false);
        ajouterNoteDeTest("Vocabulaire", "Unité 4", 4, "2026-12-01", "08:15", false);
    }

    private void ajouterNoteDeTest(String titre, String contenu, long matiere,
                                   String date, String heure, boolean favori) {
        Note n = new Note();
        n.setTitre(titre);
        n.setContenu(contenu);
        n.setMatiereId(matiere);
        n.setDate(date);
        n.setHeure(heure);
        n.setPriorite(1);
        n.setFavori(favori);
        db.insererNote(n);
    }
}