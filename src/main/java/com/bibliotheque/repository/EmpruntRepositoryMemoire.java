package com.bibliotheque.repository;

import com.bibliotheque.model.Emprunt;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Collectors;

/**
 * Implémentation en mémoire et thread-safe de EmpruntRepository utilisant ConcurrentHashMap.
 */
public class EmpruntRepositoryMemoire implements EmpruntRepository {

    private final ConcurrentMap<Integer, Emprunt> storage = new ConcurrentHashMap<>();

    @Override
    public void sauvegarder(Emprunt emprunt) {
        if (emprunt != null) {
            storage.put(emprunt.getId(), emprunt);
        }
    }

    @Override
    public Optional<Emprunt> trouverParId(int id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Emprunt> trouverTous() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public void supprimer(int id) {
        storage.remove(id);
    }

    @Override
    public List<Emprunt> trouverEmpruntsEnCoursParEtudiant(int idEtudiant) {
        return storage.values().stream()
                .filter(e -> e.getEtudiant() != null 
                        && e.getEtudiant().getId() == idEtudiant 
                        && e.estEnCours())
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Emprunt> trouverEmpruntEnCoursParLivre(String isbn) {
        if (isbn == null) {
            return Optional.empty();
        }
        return storage.values().stream()
                .filter(e -> e.getLivre() != null 
                        && isbn.equals(e.getLivre().getIsbn()) 
                        && e.estEnCours())
                .findFirst();
    }
}
