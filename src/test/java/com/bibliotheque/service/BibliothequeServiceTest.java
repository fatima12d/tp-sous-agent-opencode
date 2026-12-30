package com.bibliotheque.service;

import com.bibliotheque.exception.EntiteIntrouvableException;
import com.bibliotheque.exception.LimiteEmpruntsAtteinteException;
import com.bibliotheque.exception.LivreIndisponibleException;
import com.bibliotheque.model.Emprunt;
import com.bibliotheque.model.Etudiant;
import com.bibliotheque.model.Livre;
import com.bibliotheque.repository.EmpruntRepositoryMemoire;
import com.bibliotheque.repository.EtudiantRepositoryMemoire;
import com.bibliotheque.repository.LivreRepositoryMemoire;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BibliothequeServiceTest {

    private BibliothequeService bibliothequeService;
    private LivreRepositoryMemoire livreRepository;
    private EtudiantRepositoryMemoire etudiantRepository;
    private EmpruntRepositoryMemoire empruntRepository;

    @BeforeEach
    void setUp() {
        livreRepository = new LivreRepositoryMemoire();
        etudiantRepository = new EtudiantRepositoryMemoire();
        empruntRepository = new EmpruntRepositoryMemoire();
        bibliothequeService = new BibliothequeService(livreRepository, etudiantRepository, empruntRepository);
    }

    @Test
    void testEmpruntNormalSucces() {
        Livre livre = new Livre("Java Programming", "John Doe", "ISBN-001");
        Etudiant etudiant = new Etudiant(1, "Doe", "Alice", "alice@univ.fr");
        bibliothequeService.ajouterLivre(livre);
        bibliothequeService.ajouterEtudiant(etudiant);

        Emprunt emprunt = bibliothequeService.emprunterLivre(1, "ISBN-001");

        assertNotNull(emprunt);
        assertEquals(livre, emprunt.getLivre());
        assertEquals(etudiant, emprunt.getEtudiant());
        assertFalse(livre.isDisponible());
        assertTrue(emprunt.estEnCours());
    }

    @Test
    void testEmpruntLivreDejaEmprunteleveLivreIndisponibleException() {
        Livre livre = new Livre("Design Patterns", "Gamma et al.", "ISBN-002");
        Etudiant etudiant1 = new Etudiant(1, "Doe", "Alice", "alice@univ.fr");
        Etudiant etudiant2 = new Etudiant(2, "Smith", "Bob", "bob@univ.fr");
        bibliothequeService.ajouterLivre(livre);
        bibliothequeService.ajouterEtudiant(etudiant1);
        bibliothequeService.ajouterEtudiant(etudiant2);

        bibliothequeService.emprunterLivre(1, "ISBN-002");

        LivreIndisponibleException exception = assertThrows(LivreIndisponibleException.class, () -> {
            bibliothequeService.emprunterLivre(2, "ISBN-002");
        });
        assertTrue(exception.getMessage().contains("n'est pas disponible"));
    }

    @Test
    void testQuatriemeEmpruntRefuseEtudiantleveLimiteEmpruntsAtteinteException() {
        Etudiant etudiant = new Etudiant(1, "Doe", "Alice", "alice@univ.fr");
        bibliothequeService.ajouterEtudiant(etudiant);

        Livre livre1 = new Livre("Livre 1", "Auteur 1", "ISBN-101");
        Livre livre2 = new Livre("Livre 2", "Auteur 2", "ISBN-102");
        Livre livre3 = new Livre("Livre 3", "Auteur 3", "ISBN-103");
        Livre livre4 = new Livre("Livre 4", "Auteur 4", "ISBN-104");

        bibliothequeService.ajouterLivre(livre1);
        bibliothequeService.ajouterLivre(livre2);
        bibliothequeService.ajouterLivre(livre3);
        bibliothequeService.ajouterLivre(livre4);

        bibliothequeService.emprunterLivre(1, "ISBN-101");
        bibliothequeService.emprunterLivre(1, "ISBN-102");
        bibliothequeService.emprunterLivre(1, "ISBN-103");

        LimiteEmpruntsAtteinteException exception = assertThrows(LimiteEmpruntsAtteinteException.class, () -> {
            bibliothequeService.emprunterLivre(1, "ISBN-104");
        });
        assertTrue(exception.getMessage().contains("limite de 3 emprunts"));
    }

    @Test
    void testEtudiantIntrouvableleveEntiteIntrouvableException() {
        Livre livre = new Livre("Clean Code", "Robert C. Martin", "ISBN-003");
        bibliothequeService.ajouterLivre(livre);

        EntiteIntrouvableException exception = assertThrows(EntiteIntrouvableException.class, () -> {
            bibliothequeService.emprunterLivre(99, "ISBN-003");
        });
        assertTrue(exception.getMessage().contains("Étudiant introuvable"));
    }

    @Test
    void testLivreIntrouvableleveEntiteIntrouvableException() {
        Etudiant etudiant = new Etudiant(1, "Doe", "Alice", "alice@univ.fr");
        bibliothequeService.ajouterEtudiant(etudiant);

        EntiteIntrouvableException exception = assertThrows(EntiteIntrouvableException.class, () -> {
            bibliothequeService.emprunterLivre(1, "ISBN-999");
        });
        assertTrue(exception.getMessage().contains("Livre introuvable"));
    }

    @Test
    void testRetourLivrePuisNouvelEmpruntPossible() {
        Livre livre1 = new Livre("Livre A", "Auteur A", "ISBN-A");
        Livre livre2 = new Livre("Livre B", "Auteur B", "ISBN-B");
        Etudiant etudiant = new Etudiant(1, "Doe", "Alice", "alice@univ.fr");

        bibliothequeService.ajouterLivre(livre1);
        bibliothequeService.ajouterLivre(livre2);
        bibliothequeService.ajouterEtudiant(etudiant);

        // Emprunt et retour du livre 1
        Emprunt emprunt1 = bibliothequeService.emprunterLivre(1, "ISBN-A");
        assertFalse(livre1.isDisponible());
        assertTrue(emprunt1.estEnCours());

        bibliothequeService.retournerLivre("ISBN-A");
        assertTrue(livre1.isDisponible());
        assertFalse(emprunt1.estEnCours());

        // L'étudiant n'a plus d'emprunt en cours, il peut donc emprunter le livre 2
        Emprunt emprunt2 = bibliothequeService.emprunterLivre(1, "ISBN-B");
        assertNotNull(emprunt2);
        assertFalse(livre2.isDisponible());
        assertTrue(emprunt2.estEnCours());
    }
}
