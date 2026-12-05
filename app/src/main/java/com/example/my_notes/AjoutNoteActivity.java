package com.example.my_notes;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class AjoutNoteActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private List<Matiere> matieres;

    private EditText etTitre, etContenu, etDate, etHeure;
    private Spinner spMatiere;
    private RadioGroup rgPriorite;
    private CheckBox cbFavori;

    private long noteId = -1;            // -1 = création, sinon modification
    private Note noteEnEdition = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_ajout_note);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, windowInsets) -> {
            Insets systemBars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return windowInsets;
        });

        db = new DatabaseHelper(this);

        // Récupération des vues
        etTitre = findViewById(R.id.etTitre);
        etContenu = findViewById(R.id.etContenu);
        etDate = findViewById(R.id.etDate);
        etHeure = findViewById(R.id.etHeure);
        spMatiere = findViewById(R.id.spMatiere);
        rgPriorite = findViewById(R.id.rgPriorite);
        cbFavori = findViewById(R.id.cbFavori);
        Button btnEnregistrer = findViewById(R.id.btnEnregistrer);
        Button btnAnnuler = findViewById(R.id.btnAnnuler);

        // Le Spinner affiche les matières de la base (grâce à Matiere.toString())
        matieres = db.getMatieres();
        ArrayAdapter<Matiere> adapterMatieres = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, matieres);
        adapterMatieres.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spMatiere.setAdapter(adapterMatieres);

        // Mode création ou modification ?
        noteId = getIntent().getLongExtra("note_id", -1);
        if (noteId != -1) {
            noteEnEdition = db.getNoteParId(noteId);
            if (noteEnEdition == null) {
                noteId = -1;   // note introuvable : on repasse en création
            }
        }

        // Barre du haut avec flèche de retour
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(noteEnEdition != null
                    ? R.string.titre_modifier_note
                    : R.string.titre_nouvelle_note);
        }

        // On remplit le formulaire seulement au premier affichage
        // (après une rotation, Android restaure déjà ce que l'utilisateur a tapé)
        if (savedInstanceState == null) {
            if (noteEnEdition != null) {
                remplirFormulaire(noteEnEdition);
            } else {
                etDate.setText(dateDuJour());
            }
        }

        etDate.setOnClickListener(v -> choisirDate());
        etHeure.setOnClickListener(v -> choisirHeure());
        btnEnregistrer.setOnClickListener(v -> demanderConfirmation());
        btnAnnuler.setOnClickListener(v -> finish());
    }

    // Préremplit les champs avec une note existante (mode modification)
    private void remplirFormulaire(Note note) {
        etTitre.setText(note.getTitre());
        etContenu.setText(note.getContenu());
        etDate.setText(note.getDate());
        etHeure.setText(note.getHeure());
        cbFavori.setChecked(note.isFavori());

        for (int i = 0; i < matieres.size(); i++) {
            if (matieres.get(i).getId() == note.getMatiereId()) {
                spMatiere.setSelection(i);
                break;
            }
        }

        if (note.getPriorite() == 2) {
            rgPriorite.check(R.id.rbHaute);
        } else if (note.getPriorite() == 1) {
            rgPriorite.check(R.id.rbMoyenne);
        } else {
            rgPriorite.check(R.id.rbBasse);
        }
    }

    // Date d'aujourd'hui au format yyyy-MM-dd
    private String dateDuJour() {
        Calendar cal = Calendar.getInstance();
        return String.format(Locale.US, "%04d-%02d-%02d",
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH));
    }

    // Ouvre le calendrier
    private void choisirDate() {
        Calendar cal = Calendar.getInstance();
        String texte = etDate.getText().toString();
        if (texte.length() == 10) {   // on part de la date déjà choisie
            try {
                cal.set(Integer.parseInt(texte.substring(0, 4)),
                        Integer.parseInt(texte.substring(5, 7)) - 1,
                        Integer.parseInt(texte.substring(8, 10)));
            } catch (NumberFormatException e) {
                // date illisible : on garde la date du jour
            }
        }

        new DatePickerDialog(this,
                (view, annee, mois, jour) -> etDate.setText(
                        String.format(Locale.US, "%04d-%02d-%02d", annee, mois + 1, jour)),
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH))
                .show();
    }

    // Ouvre l'horloge
    private void choisirHeure() {
        Calendar cal = Calendar.getInstance();
        String texte = etHeure.getText().toString();
        if (texte.length() == 5) {
            try {
                cal.set(Calendar.HOUR_OF_DAY, Integer.parseInt(texte.substring(0, 2)));
                cal.set(Calendar.MINUTE, Integer.parseInt(texte.substring(3, 5)));
            } catch (NumberFormatException e) {
                // heure illisible : on garde l'heure actuelle
            }
        }

        new TimePickerDialog(this,
                (view, heure, minute) -> etHeure.setText(
                        String.format(Locale.US, "%02d:%02d", heure, minute)),
                cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true)
                .show();
    }

    // Vérifie le titre, puis demande confirmation avec un AlertDialog
    private void demanderConfirmation() {
        String titre = etTitre.getText().toString().trim();
        if (titre.isEmpty()) {
            etTitre.setError(getString(R.string.erreur_titre));
            etTitre.requestFocus();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle(R.string.enregistrer)
                .setMessage(R.string.confirm_enregistrer_msg)
                .setPositiveButton(R.string.oui, (dialog, which) -> enregistrer())
                .setNegativeButton(R.string.non, null)
                .show();
    }

    // Enregistre la note dans la base (ajout ou modification)
    private void enregistrer() {
        Note note = (noteEnEdition != null) ? noteEnEdition : new Note();

        note.setTitre(etTitre.getText().toString().trim());
        note.setContenu(etContenu.getText().toString().trim());
        note.setDate(etDate.getText().toString());
        note.setHeure(etHeure.getText().toString());
        note.setFavori(cbFavori.isChecked());
        note.setPriorite(lirePriorite());

        int position = spMatiere.getSelectedItemPosition();
        note.setMatiereId(matieres.get(position).getId());

        if (noteEnEdition != null) {
            db.modifierNote(note);
        } else {
            db.insererNote(note);
        }

        Toast.makeText(this, R.string.note_enregistree, Toast.LENGTH_SHORT).show();
        finish();   // retour à l'écran précédent, qui se recharge dans onResume
    }

    // 0 = basse, 1 = moyenne, 2 = haute
    private int lirePriorite() {
        int id = rgPriorite.getCheckedRadioButtonId();
        if (id == R.id.rbHaute) {
            return 2;
        } else if (id == R.id.rbMoyenne) {
            return 1;
        }
        return 0;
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