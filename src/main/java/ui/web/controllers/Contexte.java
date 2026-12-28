package ui.web.controllers;

import jakarta.servlet.http.HttpSession;

// Contexte de la session : acces et proprietaire des donnees.
final class Contexte {

    private Contexte() {
    }

    // Toute session valide possede une cle AES (maitre ou freelance).
    static boolean connecte(HttpSession session) {
        return session != null && session.getAttribute("aesKey") != null;
    }

    // null = donnees du compte maitre, sinon id du compte freelance connecte.
    static Integer proprietaire(HttpSession session) {
        Object valeur = session != null ? session.getAttribute("freelance") : null;
        return valeur instanceof Integer ? (Integer) valeur : null;
    }
}
