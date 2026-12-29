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
    private static final String TAG = "ACCUEIL";
    private DatabaseHelper db;
    private NoteAdapter adapter;
    private String recherche = "";
    private long matiereId = 0;
    private String matiereNom = "";
    private String tri = DatabaseHelper.TRI_DATE;
    private ActivityResultLauncher<Intent> lanceurMatieres;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate");

        if (savedInstanceState != null) {
            tri = savedInstanceState.getString("tri", DatabaseHelper.TRI_DATE);
            matiereId = savedInstanceState.getLong("matiereId", 0);
            matiereNom = savedInstanceState.getString("matiereNom", "");
        }

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_accueil);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, windowInsets) -> {
            Insets systemBars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return windowInsets;
        });

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        afficherFiltre();

        db = new DatabaseHelper(this);

        ListView lvNotes = findViewById(R.id.lvNotes);
        TextView tvVide = findViewById(R.id.tvVide);
        adapter = new NoteAdapter(this, new ArrayList<>());
        lvNotes.setAdapter(adapter);
        lvNotes.setEmptyView(tvVide);
        lvNotes.setOnItemClickListener((parent, view, position, id) -> {
            Note note = adapter.getItem(position);
            if (note != null) {
                Intent intent = new Intent(this, DetailNoteActivity.class);
                intent.putExtra("note_id", note.getId());
                startActivity(intent);
            }
        });

        Button btnAjouter = findViewById(R.id.btnAjouter);
        btnAjouter.setOnClickListener(v ->
                startActivity(new Intent(this, AjoutNoteActivity.class)));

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
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart : l'écran devient visible");
    }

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
        db.close();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("tri", tri);
        outState.putLong("matiereId", matiereId);
        outState.putString("matiereNom", matiereNom);
    }

    private void chargerNotes() {
        adapter.remplacer(db.getNotes(recherche, matiereId, tri));
    }

    private void afficherFiltre() {
        if (getSupportActionBar() != null) {
            getSupportActionBar().setSubtitle(matiereId > 0 ? matiereNom : null);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_accueil, menu);
        MenuItem itemRecherche = menu.findItem(R.id.action_search);
        SearchView searchView = (SearchView) itemRecherche.getActionView();
        searchView.setQueryHint(getString(R.string.hint_recherche));
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                recherche = newText.trim();
                chargerNotes();
                return true;
            }
        });
        return true;
    }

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
            startActivity(new Intent(this, ProfilActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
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
}