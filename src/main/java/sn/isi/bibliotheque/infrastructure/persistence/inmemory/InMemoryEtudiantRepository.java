package sn.isi.bibliotheque.infrastructure.persistence.inmemory;

import sn.isi.bibliotheque.domain.model.Etudiant;
import sn.isi.bibliotheque.domain.model.BibliothequeMetierException;
import sn.isi.bibliotheque.domain.repository.EtudiantRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class InMemoryEtudiantRepository implements EtudiantRepository {
    private final ConcurrentHashMap<String, Etudiant> storage = new ConcurrentHashMap<>();

    @Override
    public Etudiant sauvegarder(Etudiant etudiant) {
        if (etudiant == null || etudiant.getMatricule() == null) {
            throw new BibliothequeMetierException("L'étudiant ou son matricule ne peut pas être nul.");
        }
        storage.put(etudiant.getMatricule(), etudiant);
        return etudiant;
    }

    @Override
    public Optional<Etudiant> trouverParMatricule(String matricule) {
        if (matricule == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(storage.get(matricule));
    }

    @Override
    public List<Etudiant> trouverTous() {
        return List.copyOf(storage.values());
    }

    @Override
    public List<Etudiant> trouverEtudiantsBloques() {
        List<Etudiant> result = storage.values().stream()
                .filter(Etudiant::isEstBloque)
                .collect(Collectors.toList());
        return List.copyOf(result);
    }

    @Override
    public void supprimer(String matricule) {
        if (matricule != null) {
            storage.remove(matricule);
        }
    }

    @Override
    public boolean existe(String matricule) {
        return matricule != null && storage.containsKey(matricule);
    }
}
