package sn.isi.bibliotheque.domain.model;

public class BibliothequeMetierException extends RuntimeException {
    public BibliothequeMetierException(String message) {
        super(message);
    }

    public BibliothequeMetierException(String message, Throwable cause) {
        super(message, cause);
    }
}
