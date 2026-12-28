package ui.web.controllers;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import model.Projet;
import model.Transaction;
import service.ProjetService;
import service.TransactionService;
import ui.Outils;

@Controller
@RequestMapping("/transactions")
public class TransactionController {

    private final TransactionService service = new TransactionService();
    private final ProjetService projetService = new ProjetService();

    private boolean autorise(HttpSession session) {
        return session != null
                && (session.getAttribute("aesKey") != null || session.getAttribute("freelance") != null);
    }

    @GetMapping
    public String lister(Model model, HttpSession session) throws Exception {
        if (!autorise(session)) return "redirect:/login";
        model.addAttribute("title", "Argent");
        List<Transaction> transactions = service.lister();
        List<Projet> projets = projetService.lister();
        Map<Integer, String> projetNoms = new HashMap<>();
        for (Projet p : projets) {
            projetNoms.put(p.getId(), p.getNom());
        }
        model.addAttribute("transactions", transactions);
        model.addAttribute("projets", projets);
        model.addAttribute("projetNoms", projetNoms);
        model.addAttribute("revenusTotal", service.totalRevenus());
        model.addAttribute("depensesTotal", service.totalDepenses());
        return "transactions/list";
    }

    @GetMapping("/form")
    public String form(@RequestParam(name = "id", required = false) Integer id,
                       Model model, HttpSession session) throws Exception {
        if (!autorise(session)) return "redirect:/login";
        if (id != null) {
            model.addAttribute("transaction", service.trouverParId(id));
        } else {
            model.addAttribute("transaction", new Transaction(
                    0, "Revenu", BigDecimal.ZERO, null, "", null));
        }
        model.addAttribute("projets", projetService.lister());
        model.addAttribute("types", new String[]{"Revenu", "Depense"});
        return "transactions/form";
    }

    @PostMapping("/save")
    public String save(@RequestParam(name = "id", required = false) Integer id,
                       @RequestParam(name = "type") String type,
                       @RequestParam(name = "montant") String montant,
                       @RequestParam(name = "date") String date,
                       @RequestParam(name = "description", required = false) String description,
                       @RequestParam(name = "projetId", required = false) Integer projetId,
                       HttpSession session) throws Exception {
        if (!autorise(session)) return "redirect:/login";
        Transaction t = new Transaction(id == null ? 0 : id, type,
                Outils.lireMontant(montant),
                Outils.lireDate(date),
                description != null ? description.trim() : "",
                projetId);
        if (t.getId() == 0) {
            service.ajouter(t);
        } else {
            service.modifier(t);
        }
        return "redirect:/transactions";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable int id, HttpSession session) throws Exception {
        if (!autorise(session)) return "redirect:/login";
        service.supprimer(id);
        return "redirect:/transactions";
    }
}
