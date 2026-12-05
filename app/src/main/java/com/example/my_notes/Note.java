package com.example.my_notes;

public class Note {

    // Les informations d'une note
    private long id;
    private String titre;
    private String contenu;
    private long matiereId;
    private String matiereNom;
    private String date;      // format yyyy-MM-dd
    private String heure;     // format HH:mm
    private int priorite;     // 0 = basse, 1 = moyenne, 2 = haute
    private boolean favori;

    // Constructeur vide (obligatoire pour créer une note)
    public Note() {
    }

    // Getters et setters : pour lire et modifier chaque information
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getContenu() { return contenu; }
    public void setContenu(String contenu) { this.contenu = contenu; }

    public long getMatiereId() { return matiereId; }
    public void setMatiereId(long matiereId) { this.matiereId = matiereId; }

    public String getMatiereNom() { return matiereNom; }
    public void setMatiereNom(String matiereNom) { this.matiereNom = matiereNom; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getHeure() { return heure; }
    public void setHeure(String heure) { this.heure = heure; }

    public int getPriorite() { return priorite; }
    public void setPriorite(int priorite) { this.priorite = priorite; }

    public boolean isFavori() { return favori; }
    public void setFavori(boolean favori) { this.favori = favori; }
}