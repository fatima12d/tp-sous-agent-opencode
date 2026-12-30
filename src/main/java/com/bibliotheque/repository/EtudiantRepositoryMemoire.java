package com.bibliotheque.repository;

import com.bibliotheque.model.Etudiant;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Implémentation en mémoire et thread-safe de EtudiantRepository utilisant ConcurrentHashMap.
 */
public class EtudiantRepositoryMemoire implements EtudiantRepository {

    private final ConcurrentMap<Integer, Etudiant> storage = new ConcurrentHashMap<>();

    @Override
    public void sauvegarder(Etudiant etudiant) {
        if (etudiant != null) {
            storage.put(etudiant.getId(), etudiant);
        }
    }

    @Override
    public Optional<Etudiant> trouverParId(int id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Etudiant> trouverTous() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public void supprimer(int id) {
        storage.remove(id);
    }
}
