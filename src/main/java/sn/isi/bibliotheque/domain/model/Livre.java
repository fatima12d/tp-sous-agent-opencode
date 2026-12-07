package sn.isi.bibliotheque.domain.model;

public class Livre {
    private String isbn;
    private String titre;
    private String auteur;
    private int nombreExemplairesTotal;
    private int nombreExemplairesDisponibles;

    public Livre(String isbn, String titre, String auteur, int nombreExemplairesTotal) {
        if (isbn == null || isbn.trim().isEmpty()) {
            throw new BibliothequeMetierException("L'ISBN ne peut pas être nul ou vide.");
        }
        if (titre == null || titre.trim().isEmpty()) {
            throw new BibliothequeMetierException("Le titre ne peut pas être nul ou vide.");
        }
        if (auteur == null || auteur.trim().isEmpty()) {
            throw new BibliothequeMetierException("L'auteur ne peut pas être nul ou vide.");
        }
        if (nombreExemplairesTotal <= 0) {
            throw new BibliothequeMetierException("Le nombre total d'exemplaires doit être strictement positif.");
        }

        this.isbn = isbn.trim();
        this.titre = titre.trim();
        this.auteur = auteur.trim();
        this.nombreExemplairesTotal = nombreExemplairesTotal;
        this.nombreExemplairesDisponibles = nombreExemplairesTotal;
    }

    public boolean estDisponible() {
        return this.nombreExemplairesDisponibles > 0;
    }

    public void emprunterExemplaire() {
        if (!estDisponible()) {
            throw new LivreIndisponibleException("Aucun exemplaire disponible pour le livre avec l'ISBN : " + isbn);
        }
        this.nombreExemplairesDisponibles--;
    }

    public void retournerExemplaire() {
        if (this.nombreExemplairesDisponibles >= this.nombreExemplairesTotal) {
            throw new BibliothequeMetierException("Impossible de retourner un exemplaire : tous les exemplaires sont déjà disponibles.");
        }
        this.nombreExemplairesDisponibles++;
    }

    public void ajouterExemplaires(int nombre) {
        if (nombre <= 0) {
            throw new BibliothequeMetierException("Le nombre d'exemplaires à ajouter doit être strictement positif.");
        }
        this.nombreExemplairesTotal += nombre;
        this.nombreExemplairesDisponibles += nombre;
    }

    public void retirerExemplaires(int nombre) {
        if (nombre <= 0) {
            throw new BibliothequeMetierException("Le nombre d'exemplaires à retirer doit être strictement positif.");
        }
        if (this.nombreExemplairesDisponibles - nombre < 0) {
            throw new BibliothequeMetierException("Impossible de retirer autant d'exemplaires : cela dépasserait le nombre d'exemplaires actuellement empruntés.");
        }
        if (this.nombreExemplairesTotal - nombre < 0) {
            throw new BibliothequeMetierException("Impossible de retirer plus d'exemplaires que le total existant.");
        }
        this.nombreExemplairesTotal -= nombre;
        this.nombreExemplairesDisponibles -= nombre;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getTitre() {
        return titre;
    }

    public String getAuteur() {
        return auteur;
    }

    public int getNombreExemplairesTotal() {
        return nombreExemplairesTotal;
    }

    public int getNombreExemplairesDisponibles() {
        return nombreExemplairesDisponibles;
    }
}
