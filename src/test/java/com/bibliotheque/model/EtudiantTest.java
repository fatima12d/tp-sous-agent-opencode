package com.bibliotheque.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EtudiantTest {

    private Etudiant etudiant;

    @BeforeEach
    void setUp() {
        etudiant = new Etudiant(1, "Dupont", "Jean", "jean.dupont@example.com");
    }

    @Test
    void testConstructeurEtGetters() {
        assertEquals(1, etudiant.getId());
        assertEquals("Dupont", etudiant.getNom());
        assertEquals("Jean", etudiant.getPrenom());
        assertEquals("jean.dupont@example.com", etudiant.getEmail());
    }

    @Test
    void testSetters() {
        etudiant.setId(2);
        etudiant.setNom("Durand");
        etudiant.setPrenom("Marie");
        etudiant.setEmail("marie.durand@example.com");

        assertEquals(2, etudiant.getId());
        assertEquals("Durand", etudiant.getNom());
        assertEquals("Marie", etudiant.getPrenom());
        assertEquals("marie.durand@example.com", etudiant.getEmail());
    }

    @Test
    void testEqualsAndHashCode() {
        Etudiant etudiantMemeId = new Etudiant(1, "AutreNom", "AutrePrenom", "autre@example.com");
        Etudiant etudiantAutreId = new Etudiant(2, "Dupont", "Jean", "jean.dupont@example.com");

        assertEquals(etudiant, etudiantMemeId);
        assertEquals(etudiant.hashCode(), etudiantMemeId.hashCode());
        assertNotEquals(etudiant, etudiantAutreId);
        assertNotEquals(etudiant, null);
        assertNotEquals(etudiant, "ChaineDeCaracteres");
    }

    @Test
    void testToString() {
        String str = etudiant.toString();
        assertTrue(str.contains("id=1"));
        assertTrue(str.contains("nom='Dupont'"));
        assertTrue(str.contains("prenom='Jean'"));
        assertTrue(str.contains("email='jean.dupont@example.com'"));
    }
}
