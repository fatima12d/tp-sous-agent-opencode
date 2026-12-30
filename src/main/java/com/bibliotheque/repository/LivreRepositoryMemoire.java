package com.bibliotheque.repository;

import com.bibliotheque.model.Livre;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Implémentation en mémoire et thread-safe de LivreRepository utilisant ConcurrentHashMap.
 */
public class LivreRepositoryMemoire implements LivreRepository {

    private final ConcurrentMap<String, Livre> storage = new ConcurrentHashMap<>();

    @Override
    public void sauvegarder(Livre livre) {
        if (livre != null && livre.getIsbn() != null) {
            storage.put(livre.getIsbn(), livre);
        }
    }

    @Override
    public Optional<Livre> trouverParIsbn(String isbn) {
        if (isbn == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(storage.get(isbn));
    }

    @Override
    public List<Livre> trouverTous() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public void supprimer(String isbn) {
        if (isbn != null) {
            storage.remove(isbn);
        }
    }
}
