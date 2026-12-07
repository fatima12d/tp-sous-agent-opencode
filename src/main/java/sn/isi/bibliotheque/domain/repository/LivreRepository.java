package sn.isi.bibliotheque.domain.repository;

import sn.isi.bibliotheque.domain.model.Livre;
import java.util.List;
import java.util.Optional;

public interface LivreRepository {
    Livre sauvegarder(Livre livre);
    Optional<Livre> trouverParIsbn(String isbn);
    List<Livre> trouverTous();
    List<Livre> trouverParAuteur(String auteur);
    List<Livre> trouverDisponibles();
    void supprimer(String isbn);
    boolean existe(String isbn);
}
