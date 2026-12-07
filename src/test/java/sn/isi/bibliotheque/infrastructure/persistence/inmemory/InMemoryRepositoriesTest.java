package sn.isi.bibliotheque.infrastructure.persistence.inmemory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sn.isi.bibliotheque.domain.model.Etudiant;
import sn.isi.bibliotheque.domain.model.Livre;
import sn.isi.bibliotheque.domain.model.Emprunt;
import sn.isi.bibliotheque.domain.model.StatutEmprunt;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryRepositoriesTest {

    private InMemoryLivreRepository livreRepository;
    private InMemoryEtudiantRepository etudiantRepository;
    private InMemoryEmpruntRepository empruntRepository;

    @BeforeEach
    void setUp() {
        livreRepository = new InMemoryLivreRepository();
        etudiantRepository = new InMemoryEtudiantRepository();
        empruntRepository = new InMemoryEmpruntRepository();
    }

    @Test
    void testLivreRepositoryOperations() {
        Livre livre1 = new Livre("ISBN-001", "Java Programming", "Auteur A", 1);
        Livre livre2 = new Livre("ISBN-002", "Advanced Java", "Auteur B", 1);

        livreRepository.sauvegarder(livre1);
        livreRepository.sauvegarder(livre2);

        assertTrue(livreRepository.existe("ISBN-001"));
        Optional<Livre> found = livreRepository.trouverParIsbn("ISBN-001");
        assertTrue(found.isPresent());
        assertEquals("Java Programming", found.get().getTitre());

        List<Livre> tous = livreRepository.trouverTous();
        assertEquals(2, tous.size());

        List<Livre> parAuteur = livreRepository.trouverParAuteur("Auteur A");
        assertEquals(1, parAuteur.size());

        List<Livre> disponibles = livreRepository.trouverDisponibles();
        assertEquals(2, disponibles.size());

        livre1.emprunterExemplaire();
        livreRepository.sauvegarder(livre1);
        assertEquals(1, livreRepository.trouverDisponibles().size()); // livre2 (1 disp) + livre1 (1 disp) = 2 disponibles car livre1 avait 2 exemplaires initialement !

        livreRepository.supprimer("ISBN-002");
        assertFalse(livreRepository.existe("ISBN-002"));
        assertEquals(1, livreRepository.trouverTous().size());
    }

    @Test
    void testEtudiantRepositoryOperations() {
        Etudiant etu1 = new Etudiant("ETU100", "Diallo", "Fatou", "fatou.diallo@isi.sn", 3);
        Etudiant etu2 = new Etudiant("ETU101", "Ndiaye", "Cheikh", "cheikh.ndiaye@isi.sn", 2);

        etudiantRepository.sauvegarder(etu1);
        etudiantRepository.sauvegarder(etu2);

        assertTrue(etudiantRepository.existe("ETU100"));
        Optional<Etudiant> found = etudiantRepository.trouverParMatricule("ETU100");
        assertTrue(found.isPresent());
        assertEquals("Fatou", found.get().getPrenom());

        List<Etudiant> tous = etudiantRepository.trouverTous();
        assertEquals(2, tous.size());

        assertEquals(0, etudiantRepository.trouverEtudiantsBloques().size());

        etu1.bloquerCompte();
        etudiantRepository.sauvegarder(etu1);
        List<Etudiant> bloques = etudiantRepository.trouverEtudiantsBloques();
        assertEquals(1, bloques.size());
        assertEquals("ETU100", bloques.get(0).getMatricule());

        etudiantRepository.supprimer("ETU101");
        assertFalse(etudiantRepository.existe("ETU101"));
        assertEquals(1, etudiantRepository.trouverTous().size());
    }

    @Test
    void testRepositoriesUnmodifiableLists() {
        Livre dummyLivre = new Livre("ISBN-IMM", "Immutabilite", "Test", 1);
        Etudiant dummyEtu = new Etudiant("ETU-IMM", "Test", "Test", "test@isi.sn", 2);

        assertThrows(UnsupportedOperationException.class, () -> {
            livreRepository.trouverTous().add(dummyLivre);
        });
        assertThrows(UnsupportedOperationException.class, () -> {
            livreRepository.trouverParAuteur("Test").add(dummyLivre);
        });
        assertThrows(UnsupportedOperationException.class, () -> {
            livreRepository.trouverDisponibles().add(dummyLivre);
        });

        assertThrows(UnsupportedOperationException.class, () -> {
            etudiantRepository.trouverTous().add(dummyEtu);
        });
        assertThrows(UnsupportedOperationException.class, () -> {
            etudiantRepository.trouverEtudiantsBloques().add(dummyEtu);
        });

        assertThrows(UnsupportedOperationException.class, () -> {
            empruntRepository.trouverTous().add(null);
        });
        assertThrows(UnsupportedOperationException.class, () -> {
            empruntRepository.trouverParEtudiant("ETU-IMM").add(null);
        });
        assertThrows(UnsupportedOperationException.class, () -> {
            empruntRepository.trouverParLivre("ISBN-IMM").add(null);
        });
        assertThrows(UnsupportedOperationException.class, () -> {
            empruntRepository.trouverParStatut(StatutEmprunt.EN_COURS).add(null);
        });
    }
}
