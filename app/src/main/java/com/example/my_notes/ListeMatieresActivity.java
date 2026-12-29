package com.example.my_notes;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.Menu;
import android.view.MenuItem;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class ListeMatieresActivity extends AppCompatActivity {

    private DatabaseHelper db;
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

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setSubtitle(R.string.astuce_matieres);
        }

        db = new DatabaseHelper(this);

        adapter = new MatiereAdapter(this, new ArrayList<>());
        ListView lvMatieres = findViewById(R.id.lvMatieres);
        lvMatieres.setAdapter(adapter);
        chargerMatieres();

        lvMatieres.setOnItemClickListener((parent, view, position, id) -> {
            Matiere matiere = adapter.getItem(position);
            if (matiere != null) {
                renvoyerChoix(matiere.getId(), matiere.getNom());
            }
        });

        lvMatieres.setOnItemLongClickListener((parent, view, position, id) -> {
            Matiere matiere = adapter.getItem(position);
            if (matiere != null) {
                confirmerSuppression(matiere);
            }
            return true;
        });

        findViewById(R.id.btnToutes).setOnClickListener(v -> renvoyerChoix(0, ""));
    }

    private void chargerMatieres() {
        adapter.clear();
        adapter.addAll(db.getMatieres());
        adapter.notifyDataSetChanged();
    }

    private void afficherDialogueAjout() {
        EditText champ = new EditText(this);
        champ.setHint(R.string.hint_nom_matiere);
        champ.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        champ.setSingleLine(true);

        int marge = (int) (20 * getResources().getDisplayMetrics().density);
        FrameLayout conteneur = new FrameLayout(this);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(marge, marge / 2, marge, 0);
        champ.setLayoutParams(params);
        conteneur.addView(champ);

        AlertDialog dialogue = new AlertDialog.Builder(this)
                .setTitle(R.string.ajouter_matiere)
                .setView(conteneur)
                .setPositiveButton(R.string.ajouter, null)
                .setNegativeButton(R.string.annuler, null)
                .create();

        dialogue.setOnShowListener(d ->
                dialogue.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                    String nom = champ.getText().toString().trim();
                    if (nom.isEmpty()) {
                        champ.setError(getString(R.string.matiere_nom_vide));
                        return;
                    }
                    long resultat = db.insererMatiere(nom);
                    if (resultat == -1) {
                        champ.setError(getString(R.string.matiere_existe));
                        return;
                    }
                    chargerMatieres();
                    Toast.makeText(this, R.string.matiere_ajoutee, Toast.LENGTH_SHORT).show();
                    dialogue.dismiss();
                }));

        if (dialogue.getWindow() != null) {
            dialogue.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        }
        dialogue.show();
    }

    private void confirmerSuppression(Matiere matiere) {
        if (adapter.getCount() <= 1) {
            Toast.makeText(this, R.string.derniere_matiere, Toast.LENGTH_SHORT).show();
            return;
        }

        int nb = matiere.getNombreNotes();
        String message = (nb > 0)
                ? getString(R.string.supprimer_matiere_msg_notes, matiere.getNom(), nb)
                : getString(R.string.supprimer_matiere_msg, matiere.getNom());

        new AlertDialog.Builder(this)
                .setTitle(R.string.supprimer_matiere_titre)
                .setMessage(message)
                .setPositiveButton(R.string.oui, (dialog, which) -> {
                    db.supprimerMatiere(matiere.getId());
                    chargerMatieres();
                    Toast.makeText(this, R.string.matiere_supprimee, Toast.LENGTH_SHORT).show();

                    Intent resultat = new Intent();
                    resultat.putExtra("matiere_id", 0L);
                    resultat.putExtra("matiere_nom", "");
                    setResult(RESULT_OK, resultat);
                })
                .setNegativeButton(R.string.non, null)
                .show();
    }

    private void renvoyerChoix(long matiereId, String matiereNom) {
        Intent resultat = new Intent();
        resultat.putExtra("matiere_id", matiereId);
        resultat.putExtra("matiere_nom", matiereNom);
        setResult(RESULT_OK, resultat);
        finish();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_matieres, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            finish();
            return true;
        } else if (id == R.id.action_ajouter_matiere) {
            afficherDialogueAjout();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        db.close();
    }
}
