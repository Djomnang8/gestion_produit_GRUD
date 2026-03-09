package View;

import Controller.ProduitController;
import Model.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ProduitView extends JFrame {
    private JPanel formPanel = new JPanel(new GridLayout(6, 2, 5, 5));
    private JPanel buttonPanel = new JPanel();
    private JPanel searchPanel = new JPanel();

    private JTextField tNom, tPrix, tQuantite, tSpecifique, tRecherche;
    private JComboBox<String> cType;
    private JButton bAjouter, bModifier, bSupprimer, bRechercher;
    private JTable table;
    private DefaultTableModel tableModel;

    private ProduitController controller;

    public ProduitView(ProduitController controller) {
        this.controller = controller;
        this.setTitle("Gestion des Produits - Système CRUD");
        this.setSize(800, 600);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLayout(new BorderLayout());

        // --- Formulaire ---
        tNom = new JTextField();
        tPrix = new JTextField();
        tQuantite = new JTextField();
        cType = new JComboBox<>(new String[]{"Alimentaire", "Electronique"});
        tSpecifique = new JTextField();

        formPanel.add(new JLabel(" Nom:")); formPanel.add(tNom);
        formPanel.add(new JLabel(" Prix HT:")); formPanel.add(tPrix);
        formPanel.add(new JLabel(" Quantité:")); formPanel.add(tQuantite);
        formPanel.add(new JLabel(" Type:")); formPanel.add(cType);
        formPanel.add(new JLabel(" Spécificité (Date Premption/Garantie):")); formPanel.add(tSpecifique);

        // --- Boutons ---
        bAjouter = new JButton("Ajouter");
        bModifier = new JButton("Modifier");
        bSupprimer = new JButton("Supprimer");
        buttonPanel.add(bAjouter);
        buttonPanel.add(bModifier);
        buttonPanel.add(bSupprimer);


        tRecherche = new JTextField(15);
        bRechercher = new JButton("Rechercher par nom");
        searchPanel.add(new JLabel("Nom : "));
        searchPanel.add(tRecherche);
        searchPanel.add(bRechercher);

        // --- Tableau ---
        String[] colonnes = {"Nom", "Prix HT", "Quantité", "Type", "Infos"};
        tableModel = new DefaultTableModel(colonnes, 0);
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);

        // Assemblage
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        this.add(topPanel, BorderLayout.NORTH);
        this.add(scrollPane, BorderLayout.CENTER);
        this.add(searchPanel, BorderLayout.SOUTH);

        initActions();
        rafraichirTableau();
        this.setVisible(true);
    }

    private void initActions() {
        // Ajouter
        bAjouter.addActionListener(e -> {
            controller.creer_produit(recupererDepuisFormulaire());
            rafraichirTableau();
            viderChamps();
        });

        // Modifier
        bModifier.addActionListener(e -> {
            controller.updateProduit(recupererDepuisFormulaire());
            rafraichirTableau();
        });

        // Supprimer
        bSupprimer.addActionListener(e -> {
            controller.deleteProduit(tNom.getText());
            rafraichirTableau();
            viderChamps();
        });



        // Sélection dans le tableau
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int row = table.getSelectedRow();
                tNom.setText(tableModel.getValueAt(row, 0).toString());
                tPrix.setText(tableModel.getValueAt(row, 1).toString());
                tQuantite.setText(tableModel.getValueAt(row, 2).toString());
                cType.setSelectedItem(tableModel.getValueAt(row, 3).toString());
                tSpecifique.setText(tableModel.getValueAt(row, 4).toString());
            }
        });

        // Recherche
        bRechercher.addActionListener(e -> {
            String nom = tRecherche.getText();
            Produit p = controller.getProduitByNom(nom);
            if (p != null) {
                tableModel.setRowCount(0);
                ajouterLigne(p);
            } else {
                JOptionPane.showMessageDialog(this, "Produit non trouvé");
                rafraichirTableau();
            }
        });
    }

    private void rafraichirTableau() {
        tableModel.setRowCount(0);
        List<Produit> produits = controller.getAllProduits();
        for (Produit p : produits) {
            ajouterLigne(p);
        }
    }

    private void ajouterLigne(Produit p) {
        String info = (p instanceof ProduitAlimentaire) ?
                ((ProduitAlimentaire)p).getDatePeremption() :
                String.valueOf(((ProduitElectronique)p).getDureeGarantie());

        tableModel.addRow(new Object[]{
                p.getNom(), p.getPrixHT(), p.getQuantiteStock(),
                (p instanceof ProduitAlimentaire ? "Alimentaire" : "Electronique"), info
        });
    }

    private Produit recupererDepuisFormulaire() {
        String type = (String) cType.getSelectedItem();
        if ("Alimentaire".equals(type)) {
            return new ProduitAlimentaire(tNom.getText(), Double.parseDouble(tPrix.getText()),
                    Integer.parseInt(tQuantite.getText()), tSpecifique.getText());
        } else {
            return new ProduitElectronique(tNom.getText(), Double.parseDouble(tPrix.getText()),
                    Integer.parseInt(tQuantite.getText()), Integer.parseInt(tSpecifique.getText()));
        }
    }

    private void viderChamps() {
        tNom.setText(""); tPrix.setText(""); tQuantite.setText(""); tSpecifique.setText("");
    }
}