package com.example.my_notes;

public class Matiere {

    private long id;
    private String nom;
    private int nombreNotes;   // utile pour l'écran "Liste des matières"

    public Matiere() {
    }

    public Matiere(long id, String nom, int nombreNotes) {
        this.id = id;
        this.nom = nom;
        this.nombreNotes = nombreNotes;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public int getNombreNotes() { return nombreNotes; }
    public void setNombreNotes(int nombreNotes) { this.nombreNotes = nombreNotes; }

    // Le Spinner affiche le résultat de cette méthode pour chaque matière
    @Override
    public String toString() {
        return nom;
    }
}