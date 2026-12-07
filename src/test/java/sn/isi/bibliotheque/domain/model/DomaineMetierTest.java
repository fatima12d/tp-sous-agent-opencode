package sn.isi.bibliotheque.domain.model;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class DomaineMetierTest {

    @Test
    void testLivreCreationEtGestionExemplaires() {
        Livre livre = new Livre("978-2070409389", "Les Misérables", "Victor Hugo", 3);
        assertEquals("978-2070409389", livre.getIsbn());
        assertEquals(3, livre.getNombreExemplairesTotal());
        assertEquals(3, livre.getNombreExemplairesDisponibles());
        assertTrue(livre.estDisponible());

        livre.emprunterExemplaire();
        assertEquals(2, livre.getNombreExemplairesDisponibles());

        livre.retournerExemplaire();
        assertEquals(3, livre.getNombreExemplairesDisponibles());

        livre.ajouterExemplaires(2);
        assertEquals(5, livre.getNombreExemplairesTotal());
        assertEquals(5, livre.getNombreExemplairesDisponibles());

        livre.retirerExemplaires(1);
        assertEquals(4, livre.getNombreExemplairesTotal());
        assertEquals(4, livre.getNombreExemplairesDisponibles());

        assertThrows(BibliothequeMetierException.class, () -> new Livre("", "Titre", "Auteur", 2));
        assertThrows(BibliothequeMetierException.class, () -> new Livre("ISBN", "Titre", "Auteur", 0));
    }

    @Test
    void testEtudiantCreationEtGestionEmprunts() {
        Etudiant etudiant = new Etudiant("ETU001", "Diop", "Mamadou", "mamadou.diop@isi.sn", 2);
        assertEquals("ETU001", etudiant.getMatricule());
        assertTrue(etudiant.peutEmprunter());

        etudiant.incrementerEmpruntsActifs();
        assertEquals(1, etudiant.getNombreEmpruntsActifs());

        etudiant.bloquerCompte();
        assertFalse(etudiant.peutEmprunter());
        assertThrows(EtudiantNonAutoriseException.class, etudiant::incrementerEmpruntsActifs);

        etudiant.debloquerCompte();
        assertTrue(etudiant.peutEmprunter());
        etudiant.incrementerEmpruntsActifs();
        assertEquals(2, etudiant.getNombreEmpruntsActifs());
        assertFalse(etudiant.peutEmprunter()); // Quota atteint (max 2)

        etudiant.decrementerEmpruntsActifs();
        assertEquals(1, etudiant.getNombreEmpruntsActifs());
        assertTrue(etudiant.peutEmprunter());
    }

    @Test
    void testEmpruntCycleCompletEtPenalites() {
        Livre livre = new Livre("ISBN-123", "Clean Code", "Robert C. Martin", 1);
        Etudiant etudiant = new Etudiant("ETU999", "Sow", "Aissatou", "aissatou.sow@isi.sn", 3);

        LocalDate dateEmprunt = LocalDate.of(2026, 5, 1);
        Emprunt emprunt = new Emprunt(1L, etudiant, livre, dateEmprunt);

        assertEquals(StatutEmprunt.EN_COURS, emprunt.getStatut());
        assertEquals(dateEmprunt.plusDays(14), emprunt.getDateRetourPrevue());
        assertEquals(0, livre.getNombreExemplairesDisponibles());
        assertEquals(1, etudiant.getNombreEmpruntsActifs());

        // Test retard
        LocalDate dateTestAvantRetard = LocalDate.of(2026, 5, 10);
        assertFalse(emprunt.estEnRetard(dateTestAvantRetard));
        assertEquals(0, emprunt.calculerJoursDeRetard(dateTestAvantRetard));

        LocalDate dateTestApresRetard = LocalDate.of(2026, 5, 20); // 5 jours de retard (prévu le 15)
        assertTrue(emprunt.estEnRetard(dateTestApresRetard));
        assertEquals(5, emprunt.calculerJoursDeRetard(dateTestApresRetard));
        assertEquals(25.0, emprunt.calculerPenalite(dateTestApresRetard, 5.0));

        // Retour effectif
        LocalDate dateRetour = LocalDate.of(2026, 5, 20);
        emprunt.effectuerRetour(dateRetour);
        assertEquals(StatutEmprunt.RETOURNE, emprunt.getStatut());
        assertEquals(1, livre.getNombreExemplairesDisponibles());
        assertEquals(0, etudiant.getNombreEmpruntsActifs());

        // Test validation ID emprunt
        assertThrows(BibliothequeMetierException.class, () -> new Emprunt(null, etudiant, livre, LocalDate.now()));
        assertThrows(BibliothequeMetierException.class, () -> new Emprunt(0L, etudiant, livre, LocalDate.now()));
        assertThrows(BibliothequeMetierException.class, () -> new Emprunt(-1L, etudiant, livre, LocalDate.now()));
    }
}
