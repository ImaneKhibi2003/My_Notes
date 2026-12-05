package com.example.my_notes;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class AccueilActivity extends AppCompatActivity {

    private static final String TAG = "ACCUEIL";   // nom pour filtrer dans Logcat

    private DatabaseHelper db;
    private NoteAdapter adapter;

    // Filtres actuels de la liste
    private String recherche = "";
    private long matiereId = 0;                    // 0 = toutes les matières
    private String matiereNom = "";
    private String tri = DatabaseHelper.TRI_DATE;

    // Reçoit le choix fait dans l'écran des matières
    private ActivityResultLauncher<Intent> lanceurMatieres;

    // ===== CYCLE DE VIE =====

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate");

        // Après une rotation de l'écran, on retrouve le tri et la matière choisis
        if (savedInstanceState != null) {
            tri = savedInstanceState.getString("tri", DatabaseHelper.TRI_DATE);
            matiereId = savedInstanceState.getLong("matiereId", 0);
            matiereNom = savedInstanceState.getString("matiereNom", "");
        }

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
        afficherFiltre();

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

        // Récupère le choix de l'écran des matières
        lanceurMatieres = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                resultat -> {
                    if (resultat.getResultCode() == RESULT_OK && resultat.getData() != null) {
                        matiereId = resultat.getData().getLongExtra("matiere_id", 0);
                        matiereNom = resultat.getData().getStringExtra("matiere_nom");
                        afficherFiltre();
                        chargerNotes();
                    }
                });

        insererNotesDeTest();   // TEMPORAIRE : à supprimer quand l'écran d'ajout marchera
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart : l'écran devient visible");
    }

    // Recharge la liste chaque fois que l'écran redevient actif
    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume : l'écran est actif, on recharge la liste");
        chargerNotes();
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause : l'écran perd le focus");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "onStop : l'écran n'est plus visible");
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        Log.d(TAG, "onRestart : retour après un arrêt");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy : l'activité est détruite");
        db.close();   // on referme la base proprement
    }

    // Sauvegarde le tri et la matière avant une rotation de l'écran
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("tri", tri);
        outState.putLong("matiereId", matiereId);
        outState.putString("matiereNom", matiereNom);
    }

    // ===== LISTE DES NOTES =====

    // Lit la base de données et met à jour la liste
    private void chargerNotes() {
        adapter.remplacer(db.getNotes(recherche, matiereId, tri));
    }

    // Affiche le nom de la matière filtrée sous le titre de la barre
    private void afficherFiltre() {
        if (getSupportActionBar() != null) {
            getSupportActionBar().setSubtitle(matiereId > 0 ? matiereNom : null);
        }
    }

    // ===== MENU DE LA TOOLBAR =====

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
            lanceurMatieres.launch(new Intent(this, ListeMatieresActivity.class));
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