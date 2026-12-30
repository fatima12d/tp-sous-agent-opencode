package com.bibliotheque.service;

import com.bibliotheque.exception.EntiteIntrouvableException;
import com.bibliotheque.exception.LimiteEmpruntsAtteinteException;
import com.bibliotheque.exception.LivreIndisponibleException;
import com.bibliotheque.model.Emprunt;
import com.bibliotheque.model.Etudiant;
import com.bibliotheque.model.Livre;
import com.bibliotheque.repository.EmpruntRepository;
import com.bibliotheque.repository.EtudiantRepository;
import com.bibliotheque.repository.LivreRepository;

import java.time.LocalDate;
import java.util.List;

public class BibliothequeService {

    private final LivreRepository livreRepository;
    private final EtudiantRepository etudiantRepository;
    private final EmpruntRepository empruntRepository;

    public BibliothequeService(LivreRepository livreRepository,
                               EtudiantRepository etudiantRepository,
                               EmpruntRepository empruntRepository) {
        this.livreRepository = livreRepository;
        this.etudiantRepository = etudiantRepository;
        this.empruntRepository = empruntRepository;
    }

    public void ajouterLivre(Livre livre) {
        livreRepository.sauvegarder(livre);
    }

    public void ajouterEtudiant(Etudiant etudiant) {
        etudiantRepository.sauvegarder(etudiant);
    }

    public Emprunt emprunterLivre(int idEtudiant, String isbn) {
        Etudiant etudiant = etudiantRepository.trouverParId(idEtudiant)
                .orElseThrow(() -> new EntiteIntrouvableException("Étudiant introuvable avec l'id : " + idEtudiant));

        Livre livre = livreRepository.trouverParIsbn(isbn)
                .orElseThrow(() -> new EntiteIntrouvableException("Livre introuvable avec l'ISBN : " + isbn));

        if (!livre.isDisponible()) {
            throw new LivreIndisponibleException("Le livre avec l'ISBN " + isbn + " n'est pas disponible.");
        }

        List<Emprunt> empruntsEnCours = empruntRepository.trouverEmpruntsEnCoursParEtudiant(idEtudiant);
        if (empruntsEnCours.size() >= 3) {
            throw new LimiteEmpruntsAtteinteException("L'étudiant a déjà atteint la limite de 3 emprunts en cours.");
        }

        livre.setDisponible(false);
        livreRepository.sauvegarder(livre);

        int nouveauId = empruntRepository.trouverTous().size() + 1;
        Emprunt emprunt = new Emprunt(nouveauId, livre, etudiant, LocalDate.now());
        empruntRepository.sauvegarder(emprunt);

        return emprunt;
    }

    public void retournerLivre(String isbn) {
        Livre livre = livreRepository.trouverParIsbn(isbn)
                .orElseThrow(() -> new EntiteIntrouvableException("Livre introuvable avec l'ISBN : " + isbn));

        Emprunt emprunt = empruntRepository.trouverEmpruntEnCoursParLivre(isbn)
                .orElseThrow(() -> new EntiteIntrouvableException("Aucun emprunt en cours trouvé pour le livre avec l'ISBN : " + isbn));

        livre.setDisponible(true);
        livreRepository.sauvegarder(livre);

        emprunt.cloturer(LocalDate.now());
        empruntRepository.sauvegarder(emprunt);
    }

    public List<Livre> listerLivres() {
        return livreRepository.trouverTous();
    }

    public List<Etudiant> listerEtudiants() {
        return etudiantRepository.trouverTous();
    }

    public List<Emprunt> listerEmpruntsEnCours() {
        return empruntRepository.trouverTous().stream()
                .filter(Emprunt::estEnCours)
                .toList();
    }
}
