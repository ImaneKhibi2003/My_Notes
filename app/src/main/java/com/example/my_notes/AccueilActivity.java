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
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.PopupMenu;

import androidx.appcompat.widget.SearchView;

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

    // Crée le menu de la barre du haut
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_accueil, menu);

        // Configuration de la recherche
        MenuItem itemRecherche = menu.findItem(R.id.action_search);
        SearchView searchView = (SearchView) itemRecherche.getActionView();
        searchView.setQueryHint(getString(R.string.hint_recherche));
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;   // pas d'action particulière, le filtre est déjà appliqué
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                recherche = newText.trim();   // à chaque lettre tapée
                chargerNotes();
                return true;
            }
        });
        return true;
    }

    // Réagit au clic sur une icône de la barre du haut
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_tri) {
            afficherMenuTri();
            return true;
        } else if (id == R.id.action_matieres) {
            Toast.makeText(this, "L'écran Matières arrive bientôt", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_profil) {
            Toast.makeText(this, "L'écran Profil arrive bientôt", Toast.LENGTH_SHORT).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // Petit menu qui s'ouvre sous l'icône de tri
    private void afficherMenuTri() {
        View ancre = findViewById(R.id.action_tri);
        if (ancre == null) {
            ancre = findViewById(R.id.toolbar);
        }

        PopupMenu popup = new PopupMenu(this, ancre);
        popup.getMenuInflater().inflate(R.menu.menu_tri, popup.getMenu());
        popup.setOnMenuItemClickListener(choix -> {
            int idChoix = choix.getItemId();
            if (idChoix == R.id.tri_titre) {
                tri = DatabaseHelper.TRI_TITRE;
            } else if (idChoix == R.id.tri_favori) {
                tri = DatabaseHelper.TRI_FAVORI;
            } else {
                tri = DatabaseHelper.TRI_DATE;
            }
            chargerNotes();
            return true;
        });
        popup.show();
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