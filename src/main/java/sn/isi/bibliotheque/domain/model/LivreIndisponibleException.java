package sn.isi.bibliotheque.domain.model;

public class LivreIndisponibleException extends BibliothequeMetierException {
    public LivreIndisponibleException(String message) {
        super(message);
    }
}
