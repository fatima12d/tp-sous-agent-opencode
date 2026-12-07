package sn.isi.bibliotheque.application.service;

import sn.isi.bibliotheque.domain.model.Emprunt;
import sn.isi.bibliotheque.domain.model.BibliothequeMetierException;
import sn.isi.bibliotheque.domain.model.StatutEmprunt;
import sn.isi.bibliotheque.domain.repository.EmpruntRepository;
import sn.isi.bibliotheque.domain.repository.LivreRepository;
import sn.isi.bibliotheque.domain.repository.EtudiantRepository;

import java.time.LocalDate;

public class RetourService {
    private final EmpruntRepository empruntRepository;
    private final LivreRepository livreRepository;
    private final EtudiantRepository etudiantRepository;
    private final double tarifParJour;

    public RetourService(EmpruntRepository empruntRepository, LivreRepository livreRepository, EtudiantRepository etudiantRepository, double tarifParJour) {
        if (empruntRepository == null || livreRepository == null || etudiantRepository == null) {
            throw new BibliothequeMetierException("Les repositories ne peuvent pas être nuls.");
        }
        if (tarifParJour < 0) {
            throw new BibliothequeMetierException("Le tarif par jour ne peut pas être négatif.");
        }
        this.empruntRepository = empruntRepository;
        this.livreRepository = livreRepository;
        this.etudiantRepository = etudiantRepository;
        this.tarifParJour = tarifParJour;
    }

    public ResultatRetour enregistrerRetour(Long empruntId, LocalDate dateRetourEffective) {
        if (empruntId == null) {
            throw new BibliothequeMetierException("L'identifiant de l'emprunt ne peut pas être nul.");
        }
        if (dateRetourEffective == null) {
            throw new BibliothequeMetierException("La date de retour effective ne peut pas être nulle.");
        }

        Emprunt emprunt = empruntRepository.trouverParId(empruntId)
                .orElseThrow(() -> new BibliothequeMetierException("Emprunt inexistant avec l'identifiant : " + empruntId));

        if (emprunt.getStatut() == StatutEmprunt.RETOURNE) {
            throw new BibliothequeMetierException("Le livre de cet emprunt a déjà été retourné.");
        }

        emprunt.effectuerRetour(dateRetourEffective);

        long joursRetard = emprunt.calculerJoursDeRetard(dateRetourEffective);
        double penalite = emprunt.calculerPenalite(dateRetourEffective, tarifParJour);

        empruntRepository.sauvegarder(emprunt);
        livreRepository.sauvegarder(emprunt.getLivre());
        etudiantRepository.sauvegarder(emprunt.getEtudiant());

        return new ResultatRetour(emprunt, joursRetard, penalite);
    }

    public static class ResultatRetour {
        private final Emprunt emprunt;
        private final long joursRetard;
        private final double penalite;

        public ResultatRetour(Emprunt emprunt, long joursRetard, double penalite) {
            this.emprunt = emprunt;
            this.joursRetard = joursRetard;
            this.penalite = penalite;
        }

        public Emprunt getEmprunt() {
            return emprunt;
        }

        public long getJoursRetard() {
            return joursRetard;
        }

        public double getPenalite() {
            return penalite;
        }
    }
}
