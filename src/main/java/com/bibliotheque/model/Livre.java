package com.bibliotheque.model;

import java.util.Objects;

/**
 * Représente un livre dans la bibliothèque.
 */
public class Livre {

    private String titre;
    private String auteur;
    private String isbn;
    private boolean disponible;

    /**
     * Constructeur pour initialiser un livre.
     * 
     * @param titre    le titre du livre
     * @param auteur   l'auteur du livre
     * @param isbn     l'identifiant unique ISBN du livre
     */
    public Livre(String titre, String auteur, String isbn) {
        this.titre = titre;
        this.auteur = auteur;
        this.isbn = isbn;
        this.disponible = true; // Par défaut, un nouveau livre est disponible
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getAuteur() {
        return auteur;
    }

    public void setAuteur(String auteur) {
        this.auteur = auteur;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }

    /**
     * Emprunte le livre si celui-ci est disponible.
     * 
     * @throws IllegalStateException si le livre est déjà emprunté
     */
    public void emprunter() {
        if (!disponible) {
            throw new IllegalStateException("Le livre est déjà emprunté.");
        }
        this.disponible = false;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Livre livre = (Livre) o;
        return Objects.equals(isbn, livre.isbn);
    }

    @Override
    public int hashCode() {
        return Objects.hash(isbn);
    }

    @Override
    public String toString() {
        return "Livre{" +
                "titre='" + titre + '\'' +
                ", auteur='" + auteur + '\'' +
                ", isbn='" + isbn + '\'' +
                ", disponible=" + disponible +
                '}';
    }
}
