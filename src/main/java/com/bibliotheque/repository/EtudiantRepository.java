package com.bibliotheque.repository;

import com.bibliotheque.model.Etudiant;
import java.util.List;
import java.util.Optional;

public interface EtudiantRepository {
    void sauvegarder(Etudiant etudiant);
    Optional<Etudiant> trouverParId(int id);
    List<Etudiant> trouverTous();
    void supprimer(int id);
}
