# MyNotes – Gestion des notes de cours

Application Android (Java) qui permet à un étudiant de gérer ses notes de cours : créer, modifier, rechercher, trier, classer par matière et partager ses notes. Les données sont stockées localement avec SQLite.

Projet de développement mobile – Groupe G10 – EMSI

## Fonctionnalités

- **Splash** : écran de démarrage avec le logo, puis redirection automatique vers l'accueil.
- **Accueil** : liste des notes (titre, matière, date, favori), recherche par titre, tri (date, titre, favoris d'abord), accès aux matières et au profil.
- **Ajout / modification d'une note** : titre, contenu, matière, priorité, favori, date et heure de rappel, avec confirmation avant l'enregistrement.
- **Détail d'une note** : toutes les informations de la note, avec un menu pour la modifier, la supprimer (avec confirmation) ou la partager.
- **Liste des matières** : nombre de notes par matière, et filtre de l'accueil par matière.
- **Profil** : nom, prénom et filière, menu « À propos » et « Effacer toutes les notes ».

## Captures d'écran

<!-- Ajouter ici une capture par écran, par exemple :
![Accueil](screenshots/accueil.png)
-->

## Technologies

- Java, Android Studio
- Base de données SQLite (`SQLiteOpenHelper`)
- SharedPreferences pour le profil
- Composants : ListView et ArrayAdapter personnalisés, Toolbar, SearchView, PopupMenu, OptionsMenu, Spinner, RadioButton, CheckBox, DatePickerDialog, TimePickerDialog, AlertDialog

## Structure du projet

```
app/src/main/java/com/example/my_notes/
├── SplashActivity.java          Écran de démarrage
├── AccueilActivity.java         Liste, recherche, tri (cycle de vie complet)
├── AjoutNoteActivity.java       Ajout et modification d'une note
├── DetailNoteActivity.java      Détail, modification, suppression, partage
├── ListeMatieresActivity.java   Matières et nombre de notes
├── ProfilActivity.java          Profil et paramètres
├── Note.java                    Modèle d'une note
├── Matiere.java                 Modèle d'une matière
├── DatabaseHelper.java          Base SQLite (tables, requêtes)
├── NoteAdapter.java             Adapter de la liste des notes
└── MatiereAdapter.java          Adapter de la liste des matières
```

Base de données : table `matieres` (id, nom) et table `notes` (id, titre, contenu, matiere_id, date, heure, priorite, favori), reliées par une clé étrangère.

## Installer et lancer l'application

### Avec l'APK

Le fichier `apk/MyNotes.apk` peut être installé directement sur un téléphone Android (autoriser l'installation d'applications provenant de sources inconnues) ou sur un émulateur.

### Depuis le code source

1. Cloner le dépôt : `git clone <URL_DU_DEPOT>`
2. Ouvrir le dossier avec Android Studio et attendre la fin de la synchronisation Gradle.
3. Choisir un émulateur ou un téléphone, puis cliquer sur **Run**.

Pour régénérer l'APK : **Build → Generate App Bundle(s) / APK(s) → Generate APK(s)**.

## Équipe

| Membre | Parties réalisées |
|---|---|
| [Nom Prénom du membre 1] | Base de données SQLite, Splash, Accueil, Liste des matières |
| [Nom Prénom du membre 2] | Ajout / modification, Détail, Profil |

## Choix de conception

- Pas d'écran de connexion (non requis par l'enseignant) : l'application démarre directement sur l'accueil.
- Entre les écrans, seul l'identifiant de la note est transmis ; l'écran de destination relit la note dans la base, ce qui garde les données à jour.
