package com.bibliotheque.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LivreTest {

    private Livre livre;

    @BeforeEach
    void setUp() {
        livre = new Livre("Les Misérables", "Victor Hugo", "123456789");
    }

    @Test
    void testConstructeurEtGetters() {
        assertEquals("Les Misérables", livre.getTitre());
        assertEquals("Victor Hugo", livre.getAuteur());
        assertEquals("123456789", livre.getIsbn());
        assertTrue(livre.isDisponible());
    }

    @Test
    void testEmprunterSucces() {
        assertTrue(livre.isDisponible());
        livre.emprunter();
        assertFalse(livre.isDisponible());
    }

    @Test
    void testEmprunterDejaEmprunte() {
        livre.emprunter();
        assertFalse(livre.isDisponible());

        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            livre.emprunter();
        });
        assertEquals("Le livre est déjà emprunté.", exception.getMessage());
    }
}
