package ui;

import java.awt.Component;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import model.Projet;

// Petites methodes utilisees par plusieurs panneaux
public class Outils {

    public static void erreur(Component parent, Exception e) {
        JOptionPane.showMessageDialog(parent, e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    public static boolean confirmer(Component parent, String question) {
        int reponse = JOptionPane.showConfirmDialog(parent, question, "Confirmation", JOptionPane.YES_NO_OPTION);
        return reponse == JOptionPane.YES_OPTION;
    }

    // Un tableau que l'on ne peut pas modifier directement dans les cellules
    public static DefaultTableModel creerModele(String... colonnes) {
        return new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int ligne, int colonne) {
                return false;
            }
        };
    }

    // Accepte "12.5" et "12,5"
    public static BigDecimal lireMontant(String texte) throws Exception {
        try {
            return new BigDecimal(texte.trim().replace(",", "."));
        } catch (NumberFormatException e) {
            throw new Exception("Le montant doit être un nombre.");
        }
    }

    // Retourne null si le champ est vide
    public static LocalDate lireDate(String texte) throws Exception {
        if (texte.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(texte.trim());
        } catch (DateTimeParseException e) {
            throw new Exception("La date doit être au format AAAA-MM-JJ.");
        }
    }

    public static void remplirProjets(JComboBox<Projet> combo, List<Projet> projets) {
        combo.removeAllItems();
        combo.addItem(null); // premier choix vide = aucun projet
        for (Projet p : projets) {
            combo.addItem(p);
        }
    }

    public static void choisirProjet(JComboBox<Projet> combo, Integer projetId) {
        combo.setSelectedIndex(0);
        for (int i = 1; i < combo.getItemCount(); i++) {
            if (projetId != null && combo.getItemAt(i).getId() == projetId) {
                combo.setSelectedIndex(i);
            }
        }
    }

    public static Integer idProjet(JComboBox<Projet> combo) {
        Projet p = (Projet) combo.getSelectedItem();
        if (p == null) {
            return null;
        }
        return p.getId();
    }

    public static String nomProjet(List<Projet> projets, Integer projetId) {
        for (Projet p : projets) {
            if (projetId != null && p.getId() == projetId) {
                return p.getNom();
            }
        }
        return "";
    }
}
