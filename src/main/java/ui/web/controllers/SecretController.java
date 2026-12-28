package ui.web.controllers;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.crypto.SecretKey;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import model.Secret;
import model.Projet;
import service.ProjetService;
import service.SecretService;

@Controller
@RequestMapping("/secrets")
public class SecretController {

    private final SecretService service = new SecretService();
    private final ProjetService projetService = new ProjetService();

    private boolean autorise(HttpSession session) {
        return Contexte.connecte(session);
    }

    private SecretKey cle(HttpSession session) {
        return (SecretKey) session.getAttribute("aesKey");
    }

    @GetMapping
    public String lister(Model model, HttpSession session) throws Exception {
        if (!autorise(session)) return "redirect:/login";
        Integer proprietaire = Contexte.proprietaire(session);
        model.addAttribute("title", "Secrets");
        List<Secret> secrets = service.lister(cle(session), proprietaire);
        List<Projet> projets = projetService.lister(proprietaire);
        Map<Integer, String> projetNoms = new HashMap<>();
        for (Projet p : projets) {
            projetNoms.put(p.getId(), p.getNom());
        }
        model.addAttribute("secrets", secrets);
        model.addAttribute("projets", projets);
        model.addAttribute("projetNoms", projetNoms);
        return "secrets/list";
    }

    @GetMapping("/form")
    public String form(@RequestParam(name = "id", required = false) Integer id,
                       Model model, HttpSession session) throws Exception {
        if (!autorise(session)) return "redirect:/login";
        Integer proprietaire = Contexte.proprietaire(session);
        if (id != null) {
            Secret secret = service.trouverParId(id, cle(session), proprietaire);
            if (secret == null) return "redirect:/secrets";
            model.addAttribute("secret", secret);
        } else {
            model.addAttribute("secret", new Secret(0, "", "", "", "", null));
        }
        model.addAttribute("projets", projetService.lister(proprietaire));
        model.addAttribute("types", new String[]{"Mot de passe", "Clé API", "Base de données", "Autre"});
        return "secrets/form";
    }

    @PostMapping("/save")
    public String save(@RequestParam(name = "id", required = false) Integer id,
                       @RequestParam(name = "titre") String titre,
                       @RequestParam(name = "type") String type,
                       @RequestParam(name = "identifiant", required = false) String identifiant,
                       @RequestParam(name = "valeur") String valeur,
                       @RequestParam(name = "projetId", required = false) Integer projetId,
                       HttpSession session) throws Exception {
        if (!autorise(session)) return "redirect:/login";
        Integer proprietaire = Contexte.proprietaire(session);
        if (projetId != null && projetService.trouverParId(projetId, proprietaire) == null) {
            projetId = null;
        }
        Secret s = new Secret(id == null ? 0 : id, titre, type,
                identifiant != null ? identifiant.trim() : "",
                valeur, projetId);
        if (s.getId() == 0) {
            service.ajouter(s, cle(session), proprietaire);
        } else {
            service.modifier(s, cle(session), proprietaire);
        }
        return "redirect:/secrets";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable int id, HttpSession session) throws Exception {
        if (!autorise(session)) return "redirect:/login";
        service.supprimer(id, Contexte.proprietaire(session));
        return "redirect:/secrets";
    }
}
