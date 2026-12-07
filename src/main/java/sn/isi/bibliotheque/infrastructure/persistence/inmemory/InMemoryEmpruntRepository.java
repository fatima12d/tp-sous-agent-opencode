package sn.isi.bibliotheque.infrastructure.persistence.inmemory;

import sn.isi.bibliotheque.domain.model.Emprunt;
import sn.isi.bibliotheque.domain.model.StatutEmprunt;
import sn.isi.bibliotheque.domain.model.BibliothequeMetierException;
import sn.isi.bibliotheque.domain.repository.EmpruntRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

public class InMemoryEmpruntRepository implements EmpruntRepository {
    private final ConcurrentHashMap<Long, Emprunt> storage = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0L);

    @Override
    public Emprunt sauvegarder(Emprunt emprunt) {
        if (emprunt == null) {
            throw new BibliothequeMetierException("L'emprunt ne peut pas être nul.");
        }
        Long id = emprunt.getId();
        if (id == null) {
            throw new BibliothequeMetierException("L'emprunt doit posséder un identifiant valide.");
        }
        storage.put(id, emprunt);
        return emprunt;
    }

    @Override
    public Optional<Emprunt> trouverParId(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Emprunt> trouverTous() {
        return List.copyOf(storage.values());
    }

    @Override
    public List<Emprunt> trouverParEtudiant(String matricule) {
        if (matricule == null) {
            return List.of();
        }
        List<Emprunt> result = storage.values().stream()
                .filter(e -> e.getEtudiant() != null && matricule.equals(e.getEtudiant().getMatricule()))
                .collect(Collectors.toList());
        return List.copyOf(result);
    }

    @Override
    public List<Emprunt> trouverParLivre(String isbn) {
        if (isbn == null) {
            return List.of();
        }
        List<Emprunt> result = storage.values().stream()
                .filter(e -> e.getLivre() != null && isbn.equals(e.getLivre().getIsbn()))
                .collect(Collectors.toList());
        return List.copyOf(result);
    }

    @Override
    public List<Emprunt> trouverParStatut(StatutEmprunt statut) {
        if (statut == null) {
            return List.of();
        }
        List<Emprunt> result = storage.values().stream()
                .filter(e -> statut.equals(e.getStatut()))
                .collect(Collectors.toList());
        return List.copyOf(result);
    }

    @Override
    public void supprimer(Long id) {
        if (id != null) {
            storage.remove(id);
        }
    }

    @Override
    public boolean existe(Long id) {
        return id != null && storage.containsKey(id);
    }

    @Override
    public Long genererIdSuivant() {
        return sequence.incrementAndGet();
    }
}
