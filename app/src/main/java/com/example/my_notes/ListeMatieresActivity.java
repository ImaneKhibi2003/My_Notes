package com.example.my_notes;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class ListeMatieresActivity extends AppCompatActivity {

    private MatiereAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_liste_matieres);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, windowInsets) -> {
            Insets systemBars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return windowInsets;
        });

        // Barre du haut avec une flèche de retour
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Liste des matières avec leur nombre de notes
        DatabaseHelper db = new DatabaseHelper(this);
        adapter = new MatiereAdapter(this, new ArrayList<>(db.getMatieres()));
        db.close();

        ListView lvMatieres = findViewById(R.id.lvMatieres);
        lvMatieres.setAdapter(adapter);

        // Clic sur une matière : on renvoie son id et son nom à l'Accueil
        lvMatieres.setOnItemClickListener((parent, view, position, id) -> {
            Matiere matiere = adapter.getItem(position);
            if (matiere != null) {
                renvoyerChoix(matiere.getId(), matiere.getNom());
            }
        });

        // Bouton "toutes les notes" : id 0 = pas de filtre
        findViewById(R.id.btnToutes).setOnClickListener(v -> renvoyerChoix(0, ""));
    }

    // Prépare la réponse pour l'Accueil et ferme cet écran
    private void renvoyerChoix(long matiereId, String matiereNom) {
        Intent resultat = new Intent();
        resultat.putExtra("matiere_id", matiereId);
        resultat.putExtra("matiere_nom", matiereNom);
        setResult(RESULT_OK, resultat);
        finish();
    }

    // Flèche de retour dans la Toolbar : on ferme sans rien changer
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}