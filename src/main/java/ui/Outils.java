package ui;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import model.Projet;

// Petites methodes utilisees par plusieurs panneaux
public class Outils {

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

    public static String nomProjet(List<Projet> projets, Integer projetId) {
        for (Projet p : projets) {
            if (projetId != null && p.getId() == projetId) {
                return p.getNom();
            }
        }
        return "";
    }
}
