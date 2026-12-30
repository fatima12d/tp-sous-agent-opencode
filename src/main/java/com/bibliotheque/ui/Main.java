package com.bibliotheque.ui;

import com.bibliotheque.repository.EmpruntRepositoryMemoire;
import com.bibliotheque.repository.EtudiantRepositoryMemoire;
import com.bibliotheque.repository.LivreRepositoryMemoire;
import com.bibliotheque.service.BibliothequeService;

import javax.swing.*;

/**
 * Classe principale pour lancer l'application de gestion de bibliothèque Swing.
 */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Assemblage des repositories en mémoire
            LivreRepositoryMemoire livreRepository = new LivreRepositoryMemoire();
            EtudiantRepositoryMemoire etudiantRepository = new EtudiantRepositoryMemoire();
            EmpruntRepositoryMemoire empruntRepository = new EmpruntRepositoryMemoire();

            // Instanciation du service métier
            BibliothequeService bibliothequeService = new BibliothequeService(
                    livreRepository,
                    etudiantRepository,
                    empruntRepository
            );

            // Lancement de la fenêtre principale
            FenetrePrincipale fenetre = new FenetrePrincipale(bibliothequeService);
            fenetre.setVisible(true);
        });
    }
}
