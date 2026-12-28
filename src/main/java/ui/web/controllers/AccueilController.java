package ui.web.controllers;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import model.Projet;
import service.ProjetService;
import service.TransactionService;

@Controller
public class AccueilController {

    private final ProjetService projetService = new ProjetService();
    private final TransactionService transactionService = new TransactionService();

    private boolean autorise(HttpSession session) {
        return session != null
                && (session.getAttribute("aesKey") != null || session.getAttribute("freelance") != null);
    }

    @GetMapping("/accueil")
    public String accueil(Model model, HttpSession session) throws Exception {
        if (!autorise(session)) {
            return "redirect:/login";
        }

        model.addAttribute("title", "Tableau de bord");
        BigDecimal revenus = transactionService.totalRevenus();
        BigDecimal depenses = transactionService.totalDepenses();
        model.addAttribute("revenus", revenus);
        model.addAttribute("depenses", depenses);
        model.addAttribute("solde", revenus.subtract(depenses));

        List<Projet> projets = projetService.lister();
        Map<Integer, BigDecimal> revenusProjet = new HashMap<>();
        Map<Integer, BigDecimal> depensesProjet = new HashMap<>();
        for (Projet p : projets) {
            revenusProjet.put(p.getId(), transactionService.revenusProjet(p.getId()));
            depensesProjet.put(p.getId(), transactionService.depensesProjet(p.getId()));
        }
        model.addAttribute("revenusProjet", revenusProjet);
        model.addAttribute("depensesProjet", depensesProjet);

        int retard = 0;
        for (var p : projets) {
            if (p.getDateLimite() != null
                    && p.getDateLimite().isBefore(LocalDate.now())
                    && !"Terminé".equals(p.getStatut())) {
                retard++;
            }
        }
        model.addAttribute("retard", retard);
        model.addAttribute("projets", projets);
        return "accueil";
    }
}
