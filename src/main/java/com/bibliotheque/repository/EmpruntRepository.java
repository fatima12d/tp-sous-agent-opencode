package com.bibliotheque.repository;

import com.bibliotheque.model.Emprunt;
import java.util.List;
import java.util.Optional;

public interface EmpruntRepository {
    void sauvegarder(Emprunt emprunt);
    Optional<Emprunt> trouverParId(int id);
    List<Emprunt> trouverTous();
    void supprimer(int id);
    List<Emprunt> trouverEmpruntsEnCoursParEtudiant(int idEtudiant);
    Optional<Emprunt> trouverEmpruntEnCoursParLivre(String isbn);
}
