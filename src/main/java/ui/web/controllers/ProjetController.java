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
import model.Client;
import model.Projet;
import service.ClientService;
import service.ProjetService;
import ui.Outils;

@Controller
@RequestMapping("/projets")
public class ProjetController {

    private final ProjetService service = new ProjetService();
    private final ClientService clientService = new ClientService();

    private boolean autorise(HttpSession session) {
        return Contexte.connecte(session);
    }

    @GetMapping
    public String lister(Model model, HttpSession session) throws Exception {
        if (!autorise(session)) return "redirect:/login";
        Integer proprietaire = Contexte.proprietaire(session);
        model.addAttribute("title", "Projets");
        List<Projet> projets = service.lister(proprietaire);
        List<Client> clients = clientService.lister(proprietaire);
        Map<Integer, String> clientNoms = new HashMap<>();
        for (Client c : clients) {
            clientNoms.put(c.getId(), c.getNom());
        }
        model.addAttribute("projets", projets);
        model.addAttribute("clients", clients);
        model.addAttribute("clientNoms", clientNoms);
        return "projets/list";
    }

    @GetMapping("/form")
    public String form(@RequestParam(name = "id", required = false) Integer id,
                       Model model, HttpSession session) throws Exception {
        if (!autorise(session)) return "redirect:/login";
        Integer proprietaire = Contexte.proprietaire(session);
        if (id != null) {
            Projet projet = service.trouverParId(id, proprietaire);
            if (projet == null) return "redirect:/projets";
            model.addAttribute("projet", projet);
        } else {
            model.addAttribute("projet", new Projet(
                    0, "", "", BigDecimal.ZERO, "En attente", null, null));
        }
        model.addAttribute("clients", clientService.lister(proprietaire));
        model.addAttribute("statuts", new String[]{"En attente", "En cours", "Terminé"});
        return "projets/form";
    }

    @PostMapping("/save")
    public String save(@RequestParam(name = "id", required = false) Integer id,
                       @RequestParam(name = "nom") String nom,
                       @RequestParam(name = "description") String description,
                       @RequestParam(name = "budget") String budget,
                       @RequestParam(name = "statut") String statut,
                       @RequestParam(name = "dateLimite", required = false) String dateLimite,
                       @RequestParam(name = "clientId", required = false) Integer clientId,
                       HttpSession session) throws Exception {
        if (!autorise(session)) return "redirect:/login";
        Integer proprietaire = Contexte.proprietaire(session);
        if (clientId != null && clientService.trouverParId(clientId, proprietaire) == null) {
            clientId = null;
        }
        Projet p = new Projet(id == null ? 0 : id, nom, description,
                Outils.lireMontant(budget), statut,
                Outils.lireDate(dateLimite), clientId);
        if (p.getId() == 0) {
            service.ajouter(p, proprietaire);
        } else {
            service.modifier(p, proprietaire);
        }
        return "redirect:/projets";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable int id, HttpSession session) throws Exception {
        if (!autorise(session)) return "redirect:/login";
        service.supprimer(id, Contexte.proprietaire(session));
        return "redirect:/projets";
    }
}
