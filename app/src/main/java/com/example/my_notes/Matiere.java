package com.example.my_notes;

public class Matiere {
    private long id;
    private String nom;
    private int nombreNotes;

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

    @Override
    public String toString() {
        return nom;
    }
}