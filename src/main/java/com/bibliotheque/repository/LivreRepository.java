package com.bibliotheque.repository;

import com.bibliotheque.model.Livre;
import java.util.List;
import java.util.Optional;

public interface LivreRepository {
    void sauvegarder(Livre livre);
    Optional<Livre> trouverParIsbn(String isbn);
    List<Livre> trouverTous();
    void supprimer(String isbn);
}
