package com.bibliotheque.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class EmpruntTest {

    private Livre livre;
    private Etudiant etudiant;
    private LocalDate dateEmprunt;
    private Emprunt emprunt;

    @BeforeEach
    void setUp() {
        livre = new Livre("Les Misérables", "Victor Hugo", "123456789");
        etudiant = new Etudiant(1, "Dupont", "Jean", "jean.dupont@example.com");
        dateEmprunt = LocalDate.of(2026, 6, 1);
        emprunt = new Emprunt(1, livre, etudiant, dateEmprunt);
    }

    @Test
    void testConstructeurEtCalculDateRetourPrevue() {
        assertEquals(dateEmprunt, emprunt.getDateEmprunt());
        assertEquals(LocalDate.of(2026, 6, 15), emprunt.getDateRetourPrevue());
        assertNull(emprunt.getDateRetourEffective());
    }

    @Test
    void testEstEnCoursTrueQuandNonCloture() {
        assertTrue(emprunt.estEnCours());
    }

    @Test
    void testCloturerEmprunt() {
        assertTrue(emprunt.estEnCours());
        LocalDate dateRetour = LocalDate.of(2026, 6, 10);
        emprunt.cloturer(dateRetour);
        assertEquals(dateRetour, emprunt.getDateRetourEffective());
        assertFalse(emprunt.estEnCours());
    }

    @Test
    void testConstructeurAvecDateEmpruntNull() {
        Emprunt empruntNull = new Emprunt(2, livre, etudiant, null);
        assertNull(empruntNull.getDateEmprunt());
        assertNull(empruntNull.getDateRetourPrevue());
        assertNull(empruntNull.getDateRetourEffective());
        assertTrue(empruntNull.estEnCours());
    }
}
