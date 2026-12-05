package com.example.my_notes;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import java.util.List;

public class NoteAdapter extends ArrayAdapter<Note> {

    private final LayoutInflater inflater;

    public NoteAdapter(Context context, List<Note> notes) {
        super(context, 0, notes);
        inflater = LayoutInflater.from(context);
    }

    // Garde en mémoire les vues d'une ligne (évite de les rechercher à chaque fois)
    private static class ViewHolder {
        TextView tvTitre;
        TextView tvMatiere;
        TextView tvDate;
        ImageView ivFavori;
        View viPriorite;
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            // Première fois : on crée la ligne à partir de item_note.xml
            convertView = inflater.inflate(R.layout.item_note, parent, false);
            holder = new ViewHolder();
            holder.tvTitre = convertView.findViewById(R.id.tvTitre);
            holder.tvMatiere = convertView.findViewById(R.id.tvMatiere);
            holder.tvDate = convertView.findViewById(R.id.tvDate);
            holder.ivFavori = convertView.findViewById(R.id.ivFavori);
            holder.viPriorite = convertView.findViewById(R.id.viPriorite);
            convertView.setTag(holder);
        } else {
            // Ligne recyclée : on réutilise ses vues
            holder = (ViewHolder) convertView.getTag();
        }

        // On remplit la ligne avec les informations de la note
        Note note = getItem(position);
        if (note != null) {
            holder.tvTitre.setText(note.getTitre());
            holder.tvMatiere.setText(note.getMatiereNom());
            holder.tvDate.setText(formaterDateHeure(note.getDate(), note.getHeure()));
            holder.ivFavori.setVisibility(note.isFavori() ? View.VISIBLE : View.GONE);

            // Couleur de la barre : verte (basse), orange (moyenne), rouge (haute)
            int couleur;
            if (note.getPriorite() == 2) {
                couleur = R.color.priority_high;
            } else if (note.getPriorite() == 1) {
                couleur = R.color.priority_medium;
            } else {
                couleur = R.color.priority_low;
            }
            holder.viPriorite.setBackgroundColor(ContextCompat.getColor(getContext(), couleur));
        }
        return convertView;
    }

    // Remplace tout le contenu de la liste par de nouvelles notes
    public void remplacer(List<Note> nouvellesNotes) {
        clear();
        addAll(nouvellesNotes);
        notifyDataSetChanged();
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
}
