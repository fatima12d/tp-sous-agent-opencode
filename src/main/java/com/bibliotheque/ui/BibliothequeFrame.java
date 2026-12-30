package com.bibliotheque.ui;

import com.bibliotheque.model.Livre;
import com.bibliotheque.repository.LivreRepository;
import com.bibliotheque.repository.LivreRepositoryMemoire;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Optional;

/**
 * Interface graphique Swing pour tester la gestion des livres et du repository de la bibliothèque.
 */
public class BibliothequeFrame extends JFrame {

    private final LivreRepository livreRepository;

    private JTable tableLivres;
    private DefaultTableModel tableModel;

    private JTextField txtTitre;
    private JTextField txtAuteur;
    private JTextField txtIsbn;
    
    private JTextField txtIsbnEmprunt;

    public BibliothequeFrame(LivreRepository livreRepository) {
        this.livreRepository = livreRepository;
        setTitle("Gestion de Bibliothèque - Test Backend Swing");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initUI();
        chargerDonneesInitiales();
        rafraichirTable();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));

        // En-tête / Titre
        JLabel lblTitreApp = new JLabel("Application de Test - Bibliothèque", JLabel.CENTER);
        lblTitreApp.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitreApp.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(lblTitreApp, BorderLayout.NORTH);

        // Tableau des livres au centre
        String[] colonnes = {"ISBN", "Titre", "Auteur", "Disponible"};
        tableModel = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Lecture seule
            }
        };
        tableLivres = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(tableLivres);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Liste des Livres"));
        add(scrollPane, BorderLayout.CENTER);

        // Panneau inférieur (Formulaire d'ajout + Action d'emprunt)
        JPanel panelSud = new JPanel();
        panelSud.setLayout(new GridLayout(1, 2, 10, 10));
        panelSud.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 1. Panel Ajout de Livre
        JPanel panelAjout = new JPanel(new GridBagLayout());
        panelAjout.setBorder(BorderFactory.createTitledBorder("Ajouter un Livre"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        panelAjout.add(new JLabel("Titre:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0;
        txtTitre = new JTextField(15);
        panelAjout.add(txtTitre, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panelAjout.add(new JLabel("Auteur:"), gbc);
        gbc.gridx = 1; gbc.gridy = 1;
        txtAuteur = new JTextField(15);
        panelAjout.add(txtAuteur, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panelAjout.add(new JLabel("ISBN:"), gbc);
        gbc.gridx = 1; gbc.gridy = 2;
        txtIsbn = new JTextField(15);
        panelAjout.add(txtIsbn, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        JButton btnAjouter = new JButton("Ajouter le livre");
        btnAjouter.addActionListener(e -> ajouterLivre());
        panelAjout.add(btnAjouter, gbc);

        panelSud.add(panelAjout);

        // 2. Panel Emprunt de Livre
        JPanel panelEmprunt = new JPanel(new GridBagLayout());
        panelEmprunt.setBorder(BorderFactory.createTitledBorder("Emprunter un Livre"));
        GridBagConstraints gbcEmprunt = new GridBagConstraints();
        gbcEmprunt.insets = new Insets(5, 5, 5, 5);
        gbcEmprunt.fill = GridBagConstraints.HORIZONTAL;

        gbcEmprunt.gridx = 0; gbcEmprunt.gridy = 0;
        panelEmprunt.add(new JLabel("ISBN du livre:"), gbcEmprunt);
        gbcEmprunt.gridx = 1; gbcEmprunt.gridy = 0;
        txtIsbnEmprunt = new JTextField(15);
        panelEmprunt.add(txtIsbnEmprunt, gbcEmprunt);

        gbcEmprunt.gridx = 0; gbcEmprunt.gridy = 1; gbcEmprunt.gridwidth = 2;
        JButton btnEmprunter = new JButton("Emprunter");
        btnEmprunter.addActionListener(e -> emprunterLivre());
        panelEmprunt.add(btnEmprunter, gbcEmprunt);

        gbcEmprunt.gridx = 0; gbcEmprunt.gridy = 2; gbcEmprunt.gridwidth = 2;
        JButton btnRafraichir = new JButton("Rafraîchir la liste");
        btnRafraichir.addActionListener(e -> rafraichirTable());
        panelEmprunt.add(btnRafraichir, gbcEmprunt);

        panelSud.add(panelEmprunt);

        add(panelSud, BorderLayout.SOUTH);
    }

    private void chargerDonneesInitiales() {
        // Ajouter quelques données de test si vide
        if (livreRepository.trouverTous().isEmpty()) {
            livreRepository.sauvegarder(new Livre("Les Misérables", "Victor Hugo", "978-2070409228"));
            livreRepository.sauvegarder(new Livre("Le Petit Prince", "Antoine de Saint-Exupéry", "978-2070612758"));
        }
    }

    private void rafraichirTable() {
        tableModel.setRowCount(0);
        List<Livre> livres = livreRepository.trouverTous();
        for (Livre livre : livres) {
            Object[] ligne = {
                livre.getIsbn(),
                livre.getTitre(),
                livre.getAuteur(),
                livre.isDisponible() ? "Disponible" : "Emprunté"
            };
            tableModel.addRow(ligne);
        }
    }

    private void ajouterLivre() {
        String titre = txtTitre.getText().trim();
        String auteur = txtAuteur.getText().trim();
        String isbn = txtIsbn.getText().trim();

        if (titre.isEmpty() || auteur.isEmpty() || isbn.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tous les champs doivent être remplis.", "Erreur de saisie", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            // Vérifier si existe déjà
            if (livreRepository.trouverParIsbn(isbn).isPresent()) {
                JOptionPane.showMessageDialog(this, "Un livre avec cet ISBN existe déjà.", "Erreur Métier", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Livre nouveauLivre = new Livre(titre, auteur, isbn);
            livreRepository.sauvegarder(nouveauLivre);

            JOptionPane.showMessageDialog(this, "Livre ajouté avec succès !", "Succès", JOptionPane.INFORMATION_MESSAGE);
            txtTitre.setText("");
            txtAuteur.setText("");
            txtIsbn.setText("");
            rafraichirTable();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erreur lors de l'ajout : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void emprunterLivre() {
        String isbn = txtIsbnEmprunt.getText().trim();
        if (isbn.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez saisir l'ISBN du livre à emprunter.", "Erreur de saisie", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Optional<Livre> optLivre = livreRepository.trouverParIsbn(isbn);
            if (!optLivre.isPresent()) {
                JOptionPane.showMessageDialog(this, "Aucun livre trouvé avec cet ISBN.", "Erreur Métier", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Livre livre = optLivre.get();
            livre.emprunter(); // Déclenche l'exception métier si déjà emprunté
            
            // Sauvegarder l'état mis à jour dans le repository
            livreRepository.sauvegarder(livre);

            JOptionPane.showMessageDialog(this, "Le livre \"" + livre.getTitre() + "\" a été emprunté avec succès.", "Succès", JOptionPane.INFORMATION_MESSAGE);
            txtIsbnEmprunt.setText("");
            rafraichirTable();
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, "Erreur métier : " + ex.getMessage(), "Erreur Métier", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erreur inattendue : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LivreRepository repository = new LivreRepositoryMemoire();
            BibliothequeFrame frame = new BibliothequeFrame(repository);
            frame.setVisible(true);
        });
    }
}
