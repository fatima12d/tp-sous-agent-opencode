package sn.isi.bibliotheque.application;

import sn.isi.bibliotheque.domain.model.Emprunt;
import sn.isi.bibliotheque.domain.model.EmpruntIntrouvableException;
import sn.isi.bibliotheque.domain.model.BibliothequeMetierException;
import sn.isi.bibliotheque.domain.repository.EmpruntRepository;
import sn.isi.bibliotheque.domain.repository.LivreRepository;

import java.time.LocalDate;

public class RetourService {
    private final EmpruntRepository empruntRepository;
    private final LivreRepository livreRepository;
    private final double tarifPenaliteParJour;

    public RetourService(EmpruntRepository empruntRepository, LivreRepository livreRepository, double tarifPenaliteParJour) {
        if (empruntRepository == null) {
            throw new BibliothequeMetierException("L'emprunt repository ne peut pas être nul.");
        }
        if (livreRepository == null) {
            throw new BibliothequeMetierException("Le livre repository ne peut pas être nul.");
        }
        if (tarifPenaliteParJour < 0) {
            throw new BibliothequeMetierException("Le tarif de pénalité par jour ne peut pas être négatif.");
        }
        this.empruntRepository = empruntRepository;
        this.livreRepository = livreRepository;
        this.tarifPenaliteParJour = tarifPenaliteParJour;
    }

    public RetourResultat enregistrerRetour(Long empruntId, LocalDate dateRetourEffective) {
        if (empruntId == null) {
            throw new BibliothequeMetierException("L'identifiant de l'emprunt ne peut pas être nul.");
        }
        if (dateRetourEffective == null) {
            throw new BibliothequeMetierException("La date de retour effective ne peut pas être nulle.");
        }

        Emprunt emprunt = empruntRepository.trouverParId(empruntId)
                .orElseThrow(() -> new EmpruntIntrouvableException(empruntId));

        emprunt.effectuerRetour(dateRetourEffective);

        double penalite = emprunt.calculerPenalite(dateRetourEffective, tarifPenaliteParJour);

        empruntRepository.sauvegarder(emprunt);
        livreRepository.sauvegarder(emprunt.getLivre());

        return new RetourResultat(emprunt, penalite);
    }

    public static class RetourResultat {
        private final Emprunt emprunt;
        private final double penalite;

        public RetourResultat(Emprunt emprunt, double penalite) {
            this.emprunt = emprunt;
            this.penalite = penalite;
        }

        public Emprunt getEmprunt() {
            return emprunt;
        }

        public double getPenalite() {
            return penalite;
        }
    }
}
