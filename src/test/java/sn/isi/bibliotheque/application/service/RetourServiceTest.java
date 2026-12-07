package sn.isi.bibliotheque.application.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sn.isi.bibliotheque.domain.model.*;
import sn.isi.bibliotheque.domain.repository.EmpruntRepository;
import sn.isi.bibliotheque.domain.repository.EtudiantRepository;
import sn.isi.bibliotheque.domain.repository.LivreRepository;
import sn.isi.bibliotheque.infrastructure.persistence.inmemory.InMemoryEmpruntRepository;
import sn.isi.bibliotheque.infrastructure.persistence.inmemory.InMemoryEtudiantRepository;
import sn.isi.bibliotheque.infrastructure.persistence.inmemory.InMemoryLivreRepository;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class RetourServiceTest {

    private EmpruntRepository empruntRepository;
    private LivreRepository livreRepository;
    private EtudiantRepository etudiantRepository;
    private RetourService retourService;

    private Livre livre;
    private Etudiant etudiant;
    private Emprunt emprunt;

    @BeforeEach
    void setUp() {
        empruntRepository = new InMemoryEmpruntRepository();
        livreRepository = new InMemoryLivreRepository();
        etudiantRepository = new InMemoryEtudiantRepository();
        retourService = new RetourService(empruntRepository, livreRepository, etudiantRepository, 500.0);

        livre = new Livre("978-2123456789", "Clean Code", "Robert C. Martin", 2);
        livreRepository.sauvegarder(livre);

        etudiant = new Etudiant("ETU001", "Alice", "Dupont", "alice@univ.sn", 3);
        etudiantRepository.sauvegarder(etudiant);

        emprunt = new Emprunt(1L, etudiant, livre, LocalDate.of(2026, 5, 1));
        empruntRepository.sauvegarder(emprunt);
    }

    @Test
    void testRetourDansLesDelais() {
        // Date d'emprunt : 01/05/2026, Prévue : 15/05/2026. Retour le 10/05/2026.
        LocalDate dateRetour = LocalDate.of(2026, 5, 10);
        RetourService.ResultatRetour resultat = retourService.enregistrerRetour(1L, dateRetour);

        assertNotNull(resultat);
        assertEquals(StatutEmprunt.RETOURNE, resultat.getEmprunt().getStatut());
        assertEquals(dateRetour, resultat.getEmprunt().getDateRetourEffective());
        assertEquals(0, resultat.getJoursRetard());
        assertEquals(0.0, resultat.getPenalite());
        assertEquals(2, livre.getNombreExemplairesDisponibles());
        assertEquals(0, etudiant.getNombreEmpruntsActifs());
    }

    @Test
    void testRetourEnRetard() {
        // Prévue : 15/05/2026. Retour le 18/05/2026 (3 jours de retard).
        LocalDate dateRetour = LocalDate.of(2026, 5, 18);
        RetourService.ResultatRetour resultat = retourService.enregistrerRetour(1L, dateRetour);

        assertNotNull(resultat);
        assertEquals(StatutEmprunt.RETOURNE, resultat.getEmprunt().getStatut());
        assertEquals(3, resultat.getJoursRetard());
        assertEquals(1500.0, resultat.getPenalite()); // 3 * 500
        assertEquals(2, livre.getNombreExemplairesDisponibles());
        assertEquals(0, etudiant.getNombreEmpruntsActifs());
    }

    @Test
    void testEmpruntInexistant() {
        Exception exception = assertThrows(BibliothequeMetierException.class, () -> {
            retourService.enregistrerRetour(999L, LocalDate.of(2026, 5, 10));
        });
        assertTrue(exception.getMessage().contains("Emprunt inexistant"));
    }

    @Test
    void testLivreDejaRetourne() {
        LocalDate dateRetour = LocalDate.of(2026, 5, 10);
        retourService.enregistrerRetour(1L, dateRetour);

        Exception exception = assertThrows(BibliothequeMetierException.class, () -> {
            retourService.enregistrerRetour(1L, LocalDate.of(2026, 5, 11));
        });
        assertTrue(exception.getMessage().contains("déjà été retourné"));
    }
}
