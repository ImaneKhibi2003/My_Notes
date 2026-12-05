package com.example.my_notes;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class DetailNoteActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private long noteId;
    private Note note;

    private TextView tvTitre, tvMatiere, tvDateHeure, tvPriorite, tvFavori, tvContenu;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_detail_note);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, windowInsets) -> {
            Insets systemBars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return windowInsets;
        });

        // Barre du haut avec flèche de retour
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        db = new DatabaseHelper(this);
        noteId = getIntent().getLongExtra("note_id", -1);

        tvTitre = findViewById(R.id.tvTitre);
        tvMatiere = findViewById(R.id.tvMatiere);
        tvDateHeure = findViewById(R.id.tvDateHeure);
        tvPriorite = findViewById(R.id.tvPriorite);
        tvFavori = findViewById(R.id.tvFavori);
        tvContenu = findViewById(R.id.tvContenu);

        Button btnActions = findViewById(R.id.btnActions);
        btnActions.setOnClickListener(v -> afficherMenuActions(btnActions));
    }

    // Recharge la note à chaque retour (par exemple après une modification)
    @Override
    protected void onResume() {
        super.onResume();
        chargerNote();
    }

    private void chargerNote() {
        note = db.getNoteParId(noteId);
        if (note == null) {   // note introuvable ou supprimée
            finish();
            return;
        }

        tvTitre.setText(note.getTitre());
        tvMatiere.setText(getString(R.string.matiere_format, note.getMatiereNom()));

        String dateHeure = formaterDateHeure(note.getDate(), note.getHeure());
        if (dateHeure.isEmpty()) {
            dateHeure = getString(R.string.aucune_date);
        }
        tvDateHeure.setText(getString(R.string.date_format, dateHeure));

        int texteChoix;
        if (note.getPriorite() == 2) {
            texteChoix = R.string.priorite_haute;
        } else if (note.getPriorite() == 1) {
            texteChoix = R.string.priorite_moyenne;
        } else {
            texteChoix = R.string.priorite_basse;
        }
        tvPriorite.setText(getString(R.string.priorite_format, getString(texteChoix)));

        tvFavori.setText(getString(R.string.favori_format,
                getString(note.isFavori() ? R.string.oui : R.string.non)));

        tvContenu.setText(note.getContenu());
    }

    // PopupMenu : modifier, supprimer, partager
    private void afficherMenuActions(Button ancre) {
        PopupMenu popup = new PopupMenu(this, ancre);
        popup.getMenuInflater().inflate(R.menu.menu_detail, popup.getMenu());
        popup.setOnMenuItemClickListener(choix -> {
            int id = choix.getItemId();
            if (id == R.id.detail_modifier) {
                modifierNote();
            } else if (id == R.id.detail_supprimer) {
                confirmerSuppression();
            } else if (id == R.id.detail_partager) {
                partagerNote();
            }
            return true;
        });
        popup.show();
    }

    // Ouvre le formulaire en mode modification
    private void modifierNote() {
        Intent intent = new Intent(this, AjoutNoteActivity.class);
        intent.putExtra("note_id", noteId);
        startActivity(intent);
    }

    // AlertDialog de confirmation avant de supprimer
    private void confirmerSuppression() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirm_supprimer_titre)
                .setMessage(R.string.confirm_supprimer_msg)
                .setPositiveButton(R.string.oui, (dialog, which) -> {
                    db.supprimerNote(noteId);
                    Toast.makeText(this, R.string.note_supprimee, Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton(R.string.non, null)
                .show();
    }

    // Partage le texte de la note vers une autre appli (messages, mail...)
    private void partagerNote() {
        if (note == null) {
            return;
        }
        String texte = note.getTitre() + "\n" + note.getMatiereNom() + "\n\n" + note.getContenu();

        Intent envoi = new Intent(Intent.ACTION_SEND);
        envoi.setType("text/plain");
        envoi.putExtra(Intent.EXTRA_SUBJECT, note.getTitre());
        envoi.putExtra(Intent.EXTRA_TEXT, texte);
        startActivity(Intent.createChooser(envoi, getString(R.string.partager_via)));
    }

    // Transforme "2026-12-05" en "05/12/2026" (+ l'heure si elle existe)
    private String formaterDateHeure(String date, String heure) {
        String resultat = "";
        if (date != null && date.length() == 10) {
            resultat = date.substring(8, 10) + "/" + date.substring(5, 7) + "/" + date.substring(0, 4);
        }
        if (heure != null && !heure.isEmpty()) {
            resultat += resultat.isEmpty() ? heure : " · " + heure;
        }
        return resultat;
    }

    // Flèche de retour de la Toolbar
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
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