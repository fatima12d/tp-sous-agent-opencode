package sn.isi.bibliotheque.domain.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Emprunt {
    private Long id;
    private Etudiant etudiant;
    private Livre livre;
    private LocalDate dateEmprunt;
    private LocalDate dateRetourPrevue;
    private LocalDate dateRetourEffective;
    private StatutEmprunt statut;

    public Emprunt(Long id, Etudiant etudiant, Livre livre, LocalDate dateEmprunt) {
        if (id == null || id <= 0) {
            throw new BibliothequeMetierException("L'identifiant de l'emprunt ne peut pas être nul ou négatif.");
        }
        if (etudiant == null) {
            throw new BibliothequeMetierException("L'étudiant ne peut pas être nul.");
        }
        if (livre == null) {
            throw new BibliothequeMetierException("Le livre ne peut pas être nul.");
        }
        if (dateEmprunt == null) {
            throw new BibliothequeMetierException("La date d'emprunt ne peut pas être nulle.");
        }
        if (!etudiant.peutEmprunter()) {
            throw new EtudiantNonAutoriseException("L'étudiant n'est pas autorisé à emprunter (compte bloqué ou quota atteint).");
        }
        if (!livre.estDisponible()) {
            throw new LivreIndisponibleException("Le livre n'est pas disponible pour l'emprunt.");
        }

        this.id = id;
        this.etudiant = etudiant;
        this.livre = livre;
        this.dateEmprunt = dateEmprunt;
        this.dateRetourPrevue = dateEmprunt.plusDays(14);
        this.statut = StatutEmprunt.EN_COURS;

        // Mise à jour des états des objets liés
        this.etudiant.incrementerEmpruntsActifs();
        this.livre.emprunterExemplaire();
    }

    public void effectuerRetour(LocalDate dateRetourEffective) {
        if (dateRetourEffective == null) {
            throw new BibliothequeMetierException("La date de retour effective ne peut pas être nulle.");
        }
        if (dateRetourEffective.isBefore(dateEmprunt)) {
            throw new BibliothequeMetierException("La date de retour ne peut pas être antérieure à la date d'emprunt.");
        }
        if (this.statut == StatutEmprunt.RETOURNE) {
            throw new BibliothequeMetierException("Cet emprunt a déjà été retourné.");
        }

        this.dateRetourEffective = dateRetourEffective;
        this.statut = StatutEmprunt.RETOURNE;

        // Mise à jour des objets liés
        this.etudiant.decrementerEmpruntsActifs();
        this.livre.retournerExemplaire();
    }

    public boolean estEnRetard(LocalDate dateActuelle) {
        if (dateActuelle == null) {
            throw new BibliothequeMetierException("La date actuelle ne peut pas être nulle.");
        }
        if (this.statut == StatutEmprunt.RETOURNE) {
            return this.dateRetourEffective != null && this.dateRetourEffective.isAfter(dateRetourPrevue);
        }
        return dateActuelle.isAfter(dateRetourPrevue);
    }

    public long calculerJoursDeRetard(LocalDate dateActuelle) {
        if (dateActuelle == null) {
            throw new BibliothequeMetierException("La date actuelle ne peut pas être nulle.");
        }
        LocalDate dateRef = (this.statut == StatutEmprunt.RETOURNE && this.dateRetourEffective != null) 
                ? this.dateRetourEffective 
                : dateActuelle;

        if (dateRef.isAfter(dateRetourPrevue)) {
            return ChronoUnit.DAYS.between(dateRetourPrevue, dateRef);
        }
        return 0;
    }

    public double calculerPenalite(LocalDate dateActuelle, double tarifParJour) {
        if (tarifParJour < 0) {
            throw new BibliothequeMetierException("Le tarif par jour ne peut pas être négatif.");
        }
        long joursRetard = calculerJoursDeRetard(dateActuelle);
        return joursRetard * tarifParJour;
    }

    public Long getId() {
        return id;
    }

    public Etudiant getEtudiant() {
        return etudiant;
    }

    public Livre getLivre() {
        return livre;
    }

    public LocalDate getDateEmprunt() {
        return dateEmprunt;
    }

    public LocalDate getDateRetourPrevue() {
        return dateRetourPrevue;
    }

    public LocalDate getDateRetourEffective() {
        return dateRetourEffective;
    }

    public StatutEmprunt getStatut() {
        return statut;
    }
}
