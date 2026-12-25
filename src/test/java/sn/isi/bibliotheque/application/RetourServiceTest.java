package sn.isi.bibliotheque.application;

import sn.isi.bibliotheque.domain.model.*;
import sn.isi.bibliotheque.domain.repository.EmpruntRepository;
import sn.isi.bibliotheque.domain.repository.EtudiantRepository;
import sn.isi.bibliotheque.domain.repository.LivreRepository;
import sn.isi.bibliotheque.infrastructure.persistence.inmemory.InMemoryEmpruntRepository;
import sn.isi.bibliotheque.infrastructure.persistence.inmemory.InMemoryEtudiantRepository;
import sn.isi.bibliotheque.infrastructure.persistence.inmemory.InMemoryLivreRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class RetourServiceTest {

    private EmpruntRepository empruntRepository;
    private LivreRepository livreRepository;
    private EtudiantRepository etudiantRepository;
    private RetourService retourService;

    private Etudiant etudiant;
    private Livre livre;
    private Emprunt emprunt;

    @BeforeEach
    void setUp() {
        empruntRepository = new InMemoryEmpruntRepository();
        livreRepository = new InMemoryLivreRepository();
        etudiantRepository = new InMemoryEtudiantRepository();
        retourService = new RetourService(empruntRepository, livreRepository, 500.0);

        etudiant = new Etudiant("ETU001", "Diop", "Amadou", "amadou.diop@isi.sn", 3);
        etudiantRepository.sauvegarder(etudiant);

        livre = new Livre("978-2123456789", "Java Concurrency", "Auteur X", 2);
        livreRepository.sauvegarder(livre);

        emprunt = new Emprunt(1L, etudiant, livre, LocalDate.of(2026, 5, 1));
        empruntRepository.sauvegarder(emprunt);
    }

    @Test
    void testEnregistrerRetourNormalSansRetard() {
        LocalDate dateRetour = LocalDate.of(2026, 5, 10);
        RetourService.RetourResultat resultat = retourService.enregistrerRetour(1L, dateRetour);

        assertNotNull(resultat);
        assertEquals(StatutEmprunt.RETOURNE, resultat.getEmprunt().getStatut());
        assertEquals(dateRetour, resultat.getEmprunt().getDateRetourEffective());
        assertEquals(0.0, resultat.getPenalite());
        assertEquals(2, livre.getNombreExemplairesDisponibles());
        assertEquals(0, etudiant.getNombreEmpruntsActifs());
    }

    @Test
    void testEnregistrerRetourAvecRetardEtPenalite() {
        // Date emprunt: 2026-05-01, Prevue: 2026-05-15
        LocalDate dateRetour = LocalDate.of(2026, 5, 18); // 3 jours de retard
        RetourService.RetourResultat resultat = retourService.enregistrerRetour(1L, dateRetour);

        assertNotNull(resultat);
        assertEquals(StatutEmprunt.RETOURNE, resultat.getEmprunt().getStatut());
        assertEquals(3L, resultat.getEmprunt().calculerJoursDeRetard(dateRetour));
        assertEquals(1500.0, resultat.getPenalite()); // 3 * 500.0
    }

    @Test
    void testEnregistrerRetourEmpruntIntrouvable() {
        assertThrows(EmpruntIntrouvableException.class, () -> {
            retourService.enregistrerRetour(999L, LocalDate.of(2026, 5, 10));
        });
    }

    @Test
    void testEnregistrerRetourDejaRetourne() {
        LocalDate dateRetour = LocalDate.of(2026, 5, 10);
        retourService.enregistrerRetour(1L, dateRetour);

        assertThrows(BibliothequeMetierException.class, () -> {
            retourService.enregistrerRetour(1L, dateRetour);
        });
    }
}
