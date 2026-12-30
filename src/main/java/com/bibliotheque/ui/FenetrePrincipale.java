package com.bibliotheque.ui;

import com.bibliotheque.model.Emprunt;
import com.bibliotheque.model.Etudiant;
import com.bibliotheque.model.Livre;
import com.bibliotheque.service.BibliothequeService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Fenêtre principale de l'application de gestion de bibliothèque,
 * composée de trois onglets : Livres, Étudiants, Emprunts,
 * utilisant exclusivement le service métier BibliothequeService.
 */
public class FenetrePrincipale extends JFrame {

    private final BibliothequeService bibliothequeService;

    // Tableaux et modèles
    private JTable tableLivres;
    private DefaultTableModel modelLivres;

    private JTable tableEtudiants;
    private DefaultTableModel modelEtudiants;

    private JTable tableEmprunts;
    private DefaultTableModel modelEmprunts;

    // Champs de formulaire - Livres
    private JTextField txtLivreTitre;
    private JTextField txtLivreAuteur;
    private JTextField txtLivreIsbn;

    // Champs de formulaire - Étudiants
    private JTextField txtEtudiantId;
    private JTextField txtEtudiantNom;
    private JTextField txtEtudiantPrenom;
    private JTextField txtEtudiantEmail;

    // Champs de formulaire - Emprunts
    private JTextField txtEmpruntIdEtudiant;
    private JTextField txtEmpruntIsbn;

    // Champs de formulaire - Retours
    private JTextField txtRetourIsbn;

    public FenetrePrincipale(BibliothequeService bibliothequeService) {
        this.bibliothequeService = bibliothequeService;

        setTitle("Gestion de Bibliothèque - Interface Swing");
        setSize(900, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initUI();
        chargerDonneesInitiales();
        rafraichirTout();
    }

    private void initUI() {
        JTabbedPane tabbedPane = new JTabbedPane();

        // Onglet 1 : Livres
        tabbedPane.addTab("Livres", creerPanelLivres());

        // Onglet 2 : Étudiants
        tabbedPane.addTab("Étudiants", creerPanelEtudiants());

        // Onglet 3 : Emprunts
        tabbedPane.addTab("Emprunts", creerPanelEmprunts());

        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel creerPanelLivres() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Table des livres
        String[] colonnes = {"ISBN", "Titre", "Auteur", "Disponible"};
        modelLivres = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableLivres = new JTable(modelLivres);
        panel.add(new JScrollPane(tableLivres), BorderLayout.CENTER);

        // Formulaire d'ajout de livre + bouton rafraîchir
        JPanel panelSud = new JPanel(new GridBagLayout());
        panelSud.setBorder(BorderFactory.createTitledBorder("Ajouter un nouveau livre"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        panelSud.add(new JLabel("Titre :"), gbc);
        gbc.gridx = 1; gbc.gridy = 0;
        txtLivreTitre = new JTextField(15);
        panelSud.add(txtLivreTitre, gbc);

        gbc.gridx = 2; gbc.gridy = 0;
        panelSud.add(new JLabel("Auteur :"), gbc);
        gbc.gridx = 3; gbc.gridy = 0;
        txtLivreAuteur = new JTextField(15);
        panelSud.add(txtLivreAuteur, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panelSud.add(new JLabel("ISBN :"), gbc);
        gbc.gridx = 1; gbc.gridy = 1;
        txtLivreIsbn = new JTextField(15);
        panelSud.add(txtLivreIsbn, gbc);

        gbc.gridx = 2; gbc.gridy = 1; gbc.gridwidth = 2;
        JButton btnAjouterLivre = new JButton("Ajouter le livre");
        btnAjouterLivre.addActionListener(e -> ajouterLivre());
        panelSud.add(btnAjouterLivre, gbc);

        panel.add(panelSud, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel creerPanelEtudiants() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Table des étudiants
        String[] colonnes = {"ID", "Nom", "Prénom", "Email"};
        modelEtudiants = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableEtudiants = new JTable(modelEtudiants);
        panel.add(new JScrollPane(tableEtudiants), BorderLayout.CENTER);

        // Formulaire d'ajout d'étudiant
        JPanel panelSud = new JPanel(new GridBagLayout());
        panelSud.setBorder(BorderFactory.createTitledBorder("Ajouter un nouvel étudiant"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        panelSud.add(new JLabel("ID (ex: 1) :"), gbc);
        gbc.gridx = 1; gbc.gridy = 0;
        txtEtudiantId = new JTextField(10);
        panelSud.add(txtEtudiantId, gbc);

        gbc.gridx = 2; gbc.gridy = 0;
        panelSud.add(new JLabel("Nom :"), gbc);
        gbc.gridx = 3; gbc.gridy = 0;
        txtEtudiantNom = new JTextField(15);
        panelSud.add(txtEtudiantNom, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panelSud.add(new JLabel("Prénom :"), gbc);
        gbc.gridx = 1; gbc.gridy = 1;
        txtEtudiantPrenom = new JTextField(15);
        panelSud.add(txtEtudiantPrenom, gbc);

        gbc.gridx = 2; gbc.gridy = 1;
        panelSud.add(new JLabel("Email :"), gbc);
        gbc.gridx = 3; gbc.gridy = 1;
        txtEtudiantEmail = new JTextField(15);
        panelSud.add(txtEtudiantEmail, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 4;
        JButton btnAjouterEtudiant = new JButton("Ajouter l'étudiant");
        btnAjouterEtudiant.addActionListener(e -> ajouterEtudiant());
        panelSud.add(btnAjouterEtudiant, gbc);

        panel.add(panelSud, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel creerPanelEmprunts() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Table des emprunts en cours
        String[] colonnes = {"ID Emprunt", "Livre (ISBN - Titre)", "Étudiant (ID - Nom)", "Date Emprunt", "Date Retour Prévue"};
        modelEmprunts = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableEmprunts = new JTable(modelEmprunts);
        panel.add(new JScrollPane(tableEmprunts), BorderLayout.CENTER);

        // Panneau sud regroupant Emprunt et Retour
        JPanel panelSud = new JPanel(new GridLayout(1, 2, 10, 10));

        // 1. Formulaire Emprunter
        JPanel panelEmprunter = new JPanel(new GridBagLayout());
        panelEmprunter.setBorder(BorderFactory.createTitledBorder("Emprunter un livre"));
        GridBagConstraints gbcE = new GridBagConstraints();
        gbcE.insets = new Insets(5, 5, 5, 5);
        gbcE.fill = GridBagConstraints.HORIZONTAL;

        gbcE.gridx = 0; gbcE.gridy = 0;
        panelEmprunter.add(new JLabel("ID Étudiant :"), gbcE);
        gbcE.gridx = 1; gbcE.gridy = 0;
        txtEmpruntIdEtudiant = new JTextField(12);
        panelEmprunter.add(txtEmpruntIdEtudiant, gbcE);

        gbcE.gridx = 0; gbcE.gridy = 1;
        panelEmprunter.add(new JLabel("ISBN Livre :"), gbcE);
        gbcE.gridx = 1; gbcE.gridy = 1;
        txtEmpruntIsbn = new JTextField(12);
        panelEmprunter.add(txtEmpruntIsbn, gbcE);

        gbcE.gridx = 0; gbcE.gridy = 2; gbcE.gridwidth = 2;
        JButton btnEmprunter = new JButton("Effectuer l'emprunt");
        btnEmprunter.addActionListener(e -> emprunterLivre());
        panelEmprunter.add(btnEmprunter, gbcE);

        panelSud.add(panelEmprunter);

        // 2. Formulaire Retourner
        JPanel panelRetourner = new JPanel(new GridBagLayout());
        panelRetourner.setBorder(BorderFactory.createTitledBorder("Retourner un livre"));
        GridBagConstraints gbcR = new GridBagConstraints();
        gbcR.insets = new Insets(5, 5, 5, 5);
        gbcR.fill = GridBagConstraints.HORIZONTAL;

        gbcR.gridx = 0; gbcR.gridy = 0;
        panelRetourner.add(new JLabel("ISBN Livre :"), gbcR);
        gbcR.gridx = 1; gbcR.gridy = 0;
        txtRetourIsbn = new JTextField(12);
        panelRetourner.add(txtRetourIsbn, gbcR);

        gbcR.gridx = 0; gbcR.gridy = 1; gbcR.gridwidth = 2;
        JButton btnRetourner = new JButton("Effectuer le retour");
        btnRetourner.addActionListener(e -> retournerLivre());
        panelRetourner.add(btnRetourner, gbcR);

        panelSud.add(panelRetourner);

        panel.add(panelSud, BorderLayout.SOUTH);
        return panel;
    }

    private void chargerDonneesInitiales() {
        try {
            if (bibliothequeService.listerLivres().isEmpty()) {
                bibliothequeService.ajouterLivre(new Livre("Les Misérables", "Victor Hugo", "978-2070409228"));
                bibliothequeService.ajouterLivre(new Livre("Le Petit Prince", "Antoine de Saint-Exupéry", "978-2070612758"));
            }
            if (bibliothequeService.listerEtudiants().isEmpty()) {
                bibliothequeService.ajouterEtudiant(new Etudiant(1, "Dupont", "Jean", "jean.dupont@etu.fr"));
                bibliothequeService.ajouterEtudiant(new Etudiant(2, "Martin", "Alice", "alice.martin@etu.fr"));
            }
        } catch (Exception ignored) {
        }
    }

    private void rafraichirTout() {
        rafraichirLivres();
        rafraichirEtudiants();
        rafraichirEmprunts();
    }

    private void rafraichirLivres() {
        modelLivres.setRowCount(0);
        List<Livre> livres = bibliothequeService.listerLivres();
        for (Livre l : livres) {
            modelLivres.addRow(new Object[]{
                l.getIsbn(),
                l.getTitre(),
                l.getAuteur(),
                l.isDisponible() ? "Disponible" : "Emprunté"
            });
        }
    }

    private void rafraichirEtudiants() {
        modelEtudiants.setRowCount(0);
        List<Etudiant> etudiants = bibliothequeService.listerEtudiants();
        for (Etudiant etu : etudiants) {
            modelEtudiants.addRow(new Object[]{
                etu.getId(),
                etu.getNom(),
                etu.getPrenom(),
                etu.getEmail()
            });
        }
    }

    private void rafraichirEmprunts() {
        modelEmprunts.setRowCount(0);
        List<Emprunt> emprunts = bibliothequeService.listerEmpruntsEnCours();
        for (Emprunt emp : emprunts) {
            modelEmprunts.addRow(new Object[]{
                emp.getId(),
                emp.getLivre().getIsbn() + " - " + emp.getLivre().getTitre(),
                emp.getEtudiant().getId() + " - " + emp.getEtudiant().getNom() + " " + emp.getEtudiant().getPrenom(),
                emp.getDateEmprunt(),
                emp.getDateRetourPrevue()
            });
        }
    }

    private void ajouterLivre() {
        String titre = txtLivreTitre.getText().trim();
        String auteur = txtLivreAuteur.getText().trim();
        String isbn = txtLivreIsbn.getText().trim();

        if (titre.isEmpty() || auteur.isEmpty() || isbn.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tous les champs du livre doivent être remplis.", "Erreur de saisie", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Livre livre = new Livre(titre, auteur, isbn);
            bibliothequeService.ajouterLivre(livre);
            JOptionPane.showMessageDialog(this, "Livre ajouté avec succès !", "Succès", JOptionPane.INFORMATION_MESSAGE);
            txtLivreTitre.setText("");
            txtLivreAuteur.setText("");
            txtLivreIsbn.setText("");
            rafraichirTout();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erreur métier : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void ajouterEtudiant() {
        String idStr = txtEtudiantId.getText().trim();
        String nom = txtEtudiantNom.getText().trim();
        String prenom = txtEtudiantPrenom.getText().trim();
        String email = txtEtudiantEmail.getText().trim();

        if (idStr.isEmpty() || nom.isEmpty() || prenom.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tous les champs de l'étudiant doivent être remplis.", "Erreur de saisie", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int id = Integer.parseInt(idStr);
            Etudiant etudiant = new Etudiant(id, nom, prenom, email);
            bibliothequeService.ajouterEtudiant(etudiant);
            JOptionPane.showMessageDialog(this, "Étudiant ajouté avec succès !", "Succès", JOptionPane.INFORMATION_MESSAGE);
            txtEtudiantId.setText("");
            txtEtudiantNom.setText("");
            txtEtudiantPrenom.setText("");
            txtEtudiantEmail.setText("");
            rafraichirTout();
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "L'ID de l'étudiant doit être un nombre entier valide.", "Erreur de saisie", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erreur métier : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void emprunterLivre() {
        String idEtudiantStr = txtEmpruntIdEtudiant.getText().trim();
        String isbn = txtEmpruntIsbn.getText().trim();

        if (idEtudiantStr.isEmpty() || isbn.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez renseigner l'ID de l'étudiant et l'ISBN du livre.", "Erreur de saisie", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int idEtudiant = Integer.parseInt(idEtudiantStr);
            bibliothequeService.emprunterLivre(idEtudiant, isbn);
            JOptionPane.showMessageDialog(this, "Emprunt effectué avec succès !", "Succès", JOptionPane.INFORMATION_MESSAGE);
            txtEmpruntIdEtudiant.setText("");
            txtEmpruntIsbn.setText("");
            rafraichirTout();
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "L'ID de l'étudiant doit être un nombre entier valide.", "Erreur de saisie", JOptionPane.ERROR_MESSAGE);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur Métier", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void retournerLivre() {
        String isbn = txtRetourIsbn.getText().trim();

        if (isbn.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez renseigner l'ISBN du livre à retourner.", "Erreur de saisie", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            bibliothequeService.retournerLivre(isbn);
            JOptionPane.showMessageDialog(this, "Retour effectué avec succès !", "Succès", JOptionPane.INFORMATION_MESSAGE);
            txtRetourIsbn.setText("");
            rafraichirTout();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur Métier", JOptionPane.ERROR_MESSAGE);
        }
    }
}
