package com.example.my_notes;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;

import java.util.List;

public class MatiereAdapter extends ArrayAdapter<Matiere> {

    private final LayoutInflater inflater;

    public MatiereAdapter(Context context, List<Matiere> matieres) {
        super(context, 0, matieres);
        inflater = LayoutInflater.from(context);
    }

    private static class ViewHolder {
        TextView tvNom;
        TextView tvNombre;
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_matiere, parent, false);
            holder = new ViewHolder();
            holder.tvNom = convertView.findViewById(R.id.tvNomMatiere);
            holder.tvNombre = convertView.findViewById(R.id.tvNombreNotes);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Matiere matiere = getItem(position);
        if (matiere != null) {
            holder.tvNom.setText(matiere.getNom());
            int nb = matiere.getNombreNotes();
            // "1 note" ou "3 notes" selon le nombre
            holder.tvNombre.setText(
                    getContext().getResources().getQuantityString(R.plurals.nb_notes, nb, nb));
        }
        return convertView;
    }
}