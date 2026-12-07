package sn.isi.bibliotheque.domain.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class BibliothequeCompleteTest {

    private Livre livre;
    private Etudiant etudiant;

    @BeforeEach
    void setUp() {
        livre = new Livre("978-2070409389", "Les Misérables", "Victor Hugo", 2);
        etudiant = new Etudiant("ETU001", "Dupont", "Jean", "jean.dupont@isi.sn", 2);
    }

    @Test
    void testCreationLivreValideEtStock() {
        assertNotNull(livre);
        assertEquals("978-2070409389", livre.getIsbn());
        assertEquals("Les Misérables", livre.getTitre());
        assertEquals("Victor Hugo", livre.getAuteur());
        assertEquals(2, livre.getNombreExemplairesTotal());
        assertEquals(2, livre.getNombreExemplairesDisponibles());
        assertTrue(livre.estDisponible());
    }

    @Test
    void testCreationEtudiantValideEtQuotas() {
        assertNotNull(etudiant);
        assertEquals("ETU001", etudiant.getMatricule());
        assertEquals("Dupont", etudiant.getNom());
        assertEquals("Jean", etudiant.getPrenom());
        assertEquals("jean.dupont@isi.sn", etudiant.getEmail());
        assertEquals(0, etudiant.getNombreEmpruntsActifs());
        assertEquals(2, etudiant.getMaxEmpruntsAutorises());
        assertTrue(etudiant.peutEmprunter());
        assertFalse(etudiant.isEstBloque());
    }

    @Test
    void testEmpruntValideMiseAJourStocksEtCompteurs() {
        LocalDate dateEmprunt = LocalDate.of(2026, 6, 1);
        Emprunt emprunt = new Emprunt(100L, etudiant, livre, dateEmprunt);

        assertNotNull(emprunt);
        assertEquals(StatutEmprunt.EN_COURS, emprunt.getStatut());
        assertEquals(1, livre.getNombreExemplairesDisponibles());
        assertEquals(1, etudiant.getNombreEmpruntsActifs());
        assertEquals(dateEmprunt.plusDays(14), emprunt.getDateRetourPrevue());
    }

    @Test
    void testRefusEmpruntSiLivreIndisponible() {
        LocalDate dateEmprunt = LocalDate.of(2026, 6, 1);
        
        // Emprunter les 2 exemplaires disponibles
        Emprunt emprunt1 = new Emprunt(101L, etudiant, livre, dateEmprunt);
        
        Etudiant etudiant2 = new Etudiant("ETU002", "Martin", "Alice", "alice.martin@isi.sn", 2);
        Emprunt emprunt2 = new Emprunt(102L, etudiant2, livre, dateEmprunt);

        assertEquals(0, livre.getNombreExemplairesDisponibles());
        assertFalse(livre.estDisponible());

        Etudiant etudiant3 = new Etudiant("ETU003", "Bernard", "Luc", "luc.bernard@isi.sn", 2);
        assertThrows(LivreIndisponibleException.class, () -> {
            new Emprunt(103L, etudiant3, livre, dateEmprunt);
        });
    }

    @Test
    void testRetourLivreLiberationExemplaireEtQuota() {
        LocalDate dateEmprunt = LocalDate.of(2026, 6, 1);
        Emprunt emprunt = new Emprunt(104L, etudiant, livre, dateEmprunt);

        assertEquals(1, livre.getNombreExemplairesDisponibles());
        assertEquals(1, etudiant.getNombreEmpruntsActifs());

        LocalDate dateRetour = LocalDate.of(2026, 6, 5);
        emprunt.effectuerRetour(dateRetour);

        assertEquals(StatutEmprunt.RETOURNE, emprunt.getStatut());
        assertEquals(2, livre.getNombreExemplairesDisponibles());
        assertEquals(0, etudiant.getNombreEmpruntsActifs());
    }

    @Test
    void testCasErreurEtValeursInvalidesLivre() {
        assertThrows(BibliothequeMetierException.class, () -> new Livre(null, "Titre", "Auteur", 3));
        assertThrows(BibliothequeMetierException.class, () -> new Livre("   ", "Titre", "Auteur", 3));
        assertThrows(BibliothequeMetierException.class, () -> new Livre("ISBN-1", null, "Auteur", 3));
        assertThrows(BibliothequeMetierException.class, () -> new Livre("ISBN-1", "  ", "Auteur", 3));
        assertThrows(BibliothequeMetierException.class, () -> new Livre("ISBN-1", "Titre", null, 3));
        assertThrows(BibliothequeMetierException.class, () -> new Livre("ISBN-1", "Titre", "", 3));
        assertThrows(BibliothequeMetierException.class, () -> new Livre("ISBN-1", "Titre", "Auteur", 0));
        assertThrows(BibliothequeMetierException.class, () -> new Livre("ISBN-1", "Titre", "Auteur", -5));
    }

    @Test
    void testCasErreurEtValeursInvalidesEtudiant() {
        assertThrows(BibliothequeMetierException.class, () -> new Etudiant(null, "Nom", "Prenom", "email@isi.sn", 3));
        assertThrows(BibliothequeMetierException.class, () -> new Etudiant("", "Nom", "Prenom", "email@isi.sn", 3));
        assertThrows(BibliothequeMetierException.class, () -> new Etudiant("ETU", null, "Prenom", "email@isi.sn", 3));
        assertThrows(BibliothequeMetierException.class, () -> new Etudiant("ETU", "   ", "Prenom", "email@isi.sn", 3));
        assertThrows(BibliothequeMetierException.class, () -> new Etudiant("ETU", "Nom", null, "email@isi.sn", 3));
        assertThrows(BibliothequeMetierException.class, () -> new Etudiant("ETU", "Nom", "", "email@isi.sn", 3));
        assertThrows(BibliothequeMetierException.class, () -> new Etudiant("ETU", "Nom", "Prenom", null, 3));
        assertThrows(BibliothequeMetierException.class, () -> new Etudiant("ETU", "Nom", "Prenom", "  ", 3));
        assertThrows(BibliothequeMetierException.class, () -> new Etudiant("ETU", "Nom", "Prenom", "email@isi.sn", 0));
        assertThrows(BibliothequeMetierException.class, () -> new Etudiant("ETU", "Nom", "Prenom", "email@isi.sn", -1));
    }

    @Test
    void testRefusEmpruntEtudiantBloqueOuQuotaAtteint() {
        // Test étudiant bloqué
        etudiant.bloquerCompte();
        assertFalse(etudiant.peutEmprunter());
        assertThrows(EtudiantNonAutoriseException.class, () -> {
            new Emprunt(105L, etudiant, livre, LocalDate.now());
        });

        // Test quota atteint
        etudiant.debloquerCompte();
        Etudiant etudiantPetitQuota = new Etudiant("ETU002", "Petit", "Quota", "q@isi.sn", 1);
        Emprunt e1 = new Emprunt(106L, etudiantPetitQuota, livre, LocalDate.now());
        
        Livre livre2 = new Livre("ISBN-999", "Autre Livre", "Autre Auteur", 1);
        assertThrows(EtudiantNonAutoriseException.class, () -> {
            new Emprunt(107L, etudiantPetitQuota, livre2, LocalDate.now());
        });
    }
}
