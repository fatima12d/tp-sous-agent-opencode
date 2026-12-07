package sn.isi.bibliotheque.infrastructure.persistence.inmemory;

import sn.isi.bibliotheque.domain.model.Livre;
import sn.isi.bibliotheque.domain.model.BibliothequeMetierException;
import sn.isi.bibliotheque.domain.repository.LivreRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class InMemoryLivreRepository implements LivreRepository {
    private final ConcurrentHashMap<String, Livre> storage = new ConcurrentHashMap<>();

    @Override
    public Livre sauvegarder(Livre livre) {
        if (livre == null || livre.getIsbn() == null) {
            throw new BibliothequeMetierException("Le livre ou son ISBN ne peut pas être nul.");
        }
        storage.put(livre.getIsbn(), livre);
        return livre;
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
        return List.copyOf(storage.values());
    }

    @Override
    public List<Livre> trouverParAuteur(String auteur) {
        if (auteur == null) {
            return List.of();
        }
        String auteurLower = auteur.trim().toLowerCase();
        List<Livre> result = storage.values().stream()
                .filter(l -> l.getAuteur() != null && l.getAuteur().toLowerCase().contains(auteurLower))
                .collect(Collectors.toList());
        return List.copyOf(result);
    }

    @Override
    public List<Livre> trouverDisponibles() {
        List<Livre> result = storage.values().stream()
                .filter(Livre::estDisponible)
                .collect(Collectors.toList());
        return List.copyOf(result);
    }

    @Override
    public void supprimer(String isbn) {
        if (isbn != null) {
            storage.remove(isbn);
        }
    }

    @Override
    public boolean existe(String isbn) {
        return isbn != null && storage.containsKey(isbn);
    }
}
