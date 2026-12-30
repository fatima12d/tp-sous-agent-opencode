package com.bibliotheque.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Représente un emprunt de livre par un étudiant dans la bibliothèque.
 */
public class Emprunt {

    private int id;
    private Livre livre;
    private Etudiant etudiant;
    private LocalDate dateEmprunt;
    private LocalDate dateRetourPrevue;
    private LocalDate dateRetourEffective;

    /**
     * Constructeur pour initialiser un emprunt.
     * 
     * @param id          l'identifiant unique de l'emprunt
     * @param livre       le livre emprunté
     * @param etudiant    l'étudiant qui emprunte
     * @param dateEmprunt la date de l'emprunt
     */
    public Emprunt(int id, Livre livre, Etudiant etudiant, LocalDate dateEmprunt) {
        this.id = id;
        this.livre = livre;
        this.etudiant = etudiant;
        this.dateEmprunt = dateEmprunt;
        if (dateEmprunt != null) {
            this.dateRetourPrevue = dateEmprunt.plusDays(14);
        } else {
            this.dateRetourPrevue = null;
        }
        this.dateRetourEffective = null;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Livre getLivre() {
        return livre;
    }

    public void setLivre(Livre livre) {
        this.livre = livre;
    }

    public Etudiant getEtudiant() {
        return etudiant;
    }

    public void setEtudiant(Etudiant etudiant) {
        this.etudiant = etudiant;
    }

    public LocalDate getDateEmprunt() {
        return dateEmprunt;
    }

    public void setDateEmprunt(LocalDate dateEmprunt) {
        this.dateEmprunt = dateEmprunt;
    }

    public LocalDate getDateRetourPrevue() {
        return dateRetourPrevue;
    }

    public void setDateRetourPrevue(LocalDate dateRetourPrevue) {
        this.dateRetourPrevue = dateRetourPrevue;
    }

    public LocalDate getDateRetourEffective() {
        return dateRetourEffective;
    }

    public void setDateRetourEffective(LocalDate dateRetourEffective) {
        this.dateRetourEffective = dateRetourEffective;
    }

    /**
     * Renvoie true si l'emprunt est toujours en cours (dateRetourEffective est null).
     * 
     * @return true si en cours, false sinon
     */
    public boolean estEnCours() {
        return this.dateRetourEffective == null;
    }

    /**
     * Clôture l'emprunt en assignant la date de retour effective.
     * 
     * @param date la date de retour effective
     */
    public void cloturer(LocalDate date) {
        this.dateRetourEffective = date;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Emprunt emprunt = (Emprunt) o;
        return id == emprunt.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Emprunt{" +
                "id=" + id +
                ", livre=" + livre +
                ", etudiant=" + etudiant +
                ", dateEmprunt=" + dateEmprunt +
                ", dateRetourPrevue=" + dateRetourPrevue +
                ", dateRetourEffective=" + dateRetourEffective +
                '}';
    }
}
