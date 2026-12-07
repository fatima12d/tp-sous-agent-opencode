package sn.isi.bibliotheque.domain.model;

public class Etudiant {
    private String matricule;
    private String nom;
    private String prenom;
    private String email;
    private int nombreEmpruntsActifs;
    private int maxEmpruntsAutorises;
    private boolean estBloque;

    public Etudiant(String matricule, String nom, String prenom, String email, int maxEmpruntsAutorises) {
        if (matricule == null || matricule.trim().isEmpty()) {
            throw new BibliothequeMetierException("Le matricule ne peut pas être nul ou vide.");
        }
        if (nom == null || nom.trim().isEmpty()) {
            throw new BibliothequeMetierException("Le nom ne peut pas être nul ou vide.");
        }
        if (prenom == null || prenom.trim().isEmpty()) {
            throw new BibliothequeMetierException("Le prénom ne peut pas être nul ou vide.");
        }
        if (email == null || email.trim().isEmpty()) {
            throw new BibliothequeMetierException("L'email ne peut pas être nul ou vide.");
        }
        if (maxEmpruntsAutorises <= 0) {
            throw new BibliothequeMetierException("Le nombre maximal d'emprunts autorisés doit être strictement positif.");
        }

        this.matricule = matricule.trim();
        this.nom = nom.trim();
        this.prenom = prenom.trim();
        this.email = email.trim();
        this.maxEmpruntsAutorises = maxEmpruntsAutorises;
        this.nombreEmpruntsActifs = 0;
        this.estBloque = false;
    }

    public boolean peutEmprunter() {
        return !estBloque && (nombreEmpruntsActifs < maxEmpruntsAutorises);
    }

    public void incrementerEmpruntsActifs() {
        if (!peutEmprunter()) {
            throw new EtudiantNonAutoriseException("L'étudiant ne peut pas effectuer d'emprunt supplémentaire (bloqué ou quota atteint).");
        }
        this.nombreEmpruntsActifs++;
    }

    public void decrementerEmpruntsActifs() {
        if (this.nombreEmpruntsActifs <= 0) {
            throw new BibliothequeMetierException("Le nombre d'emprunts actifs est déjà à zéro.");
        }
        this.nombreEmpruntsActifs--;
    }

    public void bloquerCompte() {
        this.estBloque = true;
    }

    public void debloquerCompte() {
        this.estBloque = false;
    }

    public String getMatricule() {
        return matricule;
    }

    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public String getEmail() {
        return email;
    }

    public int getNombreEmpruntsActifs() {
        return nombreEmpruntsActifs;
    }

    public int getMaxEmpruntsAutorises() {
        return maxEmpruntsAutorises;
    }

    public boolean isEstBloque() {
        return estBloque;
    }
}
