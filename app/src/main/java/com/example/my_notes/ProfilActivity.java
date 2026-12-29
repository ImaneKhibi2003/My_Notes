package com.example.my_notes;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class ProfilActivity extends AppCompatActivity {

    private static final String PREFS = "profil";
    private SharedPreferences prefs;
    private EditText etNom, etPrenom, etFiliere;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_profil);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, windowInsets) -> {
            Insets systemBars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return windowInsets;
        });

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);

        etNom = findViewById(R.id.etNom);
        etPrenom = findViewById(R.id.etPrenom);
        etFiliere = findViewById(R.id.etFiliere);
        Button btnEnregistrer = findViewById(R.id.btnEnregistrerProfil);

        if (savedInstanceState == null) {
            etNom.setText(prefs.getString("nom", ""));
            etPrenom.setText(prefs.getString("prenom", ""));
            etFiliere.setText(prefs.getString("filiere", ""));
        }

        btnEnregistrer.setOnClickListener(v -> {
            prefs.edit()
                    .putString("nom", etNom.getText().toString().trim())
                    .putString("prenom", etPrenom.getText().toString().trim())
                    .putString("filiere", etFiliere.getText().toString().trim())
                    .apply();
            Toast.makeText(this, R.string.profil_enregistre, Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_profil, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == android.R.id.home) {
            finish();
            return true;
        } else if (id == R.id.action_apropos) {
            afficherAPropos();
            return true;
        } else if (id == R.id.action_effacer) {
            confirmerEffacement();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void afficherAPropos() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.menu_apropos)
                .setMessage(R.string.apropos_message)
                .setPositiveButton(R.string.fermer, null)
                .show();
    }

    private void confirmerEffacement() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirm_effacer_titre)
                .setMessage(R.string.confirm_effacer_msg)
                .setPositiveButton(R.string.oui, (dialog, which) -> {
                    DatabaseHelper db = new DatabaseHelper(this);
                    db.supprimerToutesLesNotes();
                    db.close();
                    Toast.makeText(this, R.string.notes_effacees, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.non, null)
                .show();
    }
}