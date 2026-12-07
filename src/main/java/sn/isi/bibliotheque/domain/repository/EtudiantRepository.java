package sn.isi.bibliotheque.domain.repository;

import sn.isi.bibliotheque.domain.model.Etudiant;
import java.util.List;
import java.util.Optional;

public interface EtudiantRepository {
    Etudiant sauvegarder(Etudiant etudiant);
    Optional<Etudiant> trouverParMatricule(String matricule);
    List<Etudiant> trouverTous();
    List<Etudiant> trouverEtudiantsBloques();
    void supprimer(String matricule);
    boolean existe(String matricule);
}

