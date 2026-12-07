package sn.isi.bibliotheque.domain.model;

public class EmpruntIntrouvableException extends BibliothequeMetierException {
    public EmpruntIntrouvableException(String message) {
        super(message);
    }

    public EmpruntIntrouvableException(Long id) {
        super("L'emprunt avec l'identifiant " + id + " est introuvable.");
    }
}
