package sn.isi.bibliotheque.domain.repository;

import sn.isi.bibliotheque.domain.model.Emprunt;
import sn.isi.bibliotheque.domain.model.StatutEmprunt;
import java.util.List;
import java.util.Optional;

public interface EmpruntRepository {
    Emprunt sauvegarder(Emprunt emprunt);
    Optional<Emprunt> trouverParId(Long id);
    List<Emprunt> trouverTous();
    List<Emprunt> trouverParEtudiant(String matricule);
    List<Emprunt> trouverParLivre(String isbn);
    List<Emprunt> trouverParStatut(StatutEmprunt statut);
    void supprimer(Long id);
    boolean existe(Long id);
    Long genererIdSuivant();
}
