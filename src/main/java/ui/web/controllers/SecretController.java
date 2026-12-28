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
import service.CoffreService;
import service.ProjetService;
import service.SecretService;

@Controller
@RequestMapping("/secrets")
public class SecretController {

    private final SecretService service = new SecretService();
    private final ProjetService projetService = new ProjetService();
    private final CoffreService coffreService = new CoffreService();

    // Retourne null si le coffre est deja deverrouille (cle AES en session),
    // sinon la page vers laquelle rediriger.
    private String redirection(HttpSession session) {
        if (session != null && session.getAttribute("aesKey") != null) {
            return null;
        }
        if (session != null && session.getAttribute("freelance") != null) {
            return "redirect:/secrets/deverrouiller";
        }
        return "redirect:/login";
    }

    private SecretKey cle(HttpSession session) {
        return (SecretKey) session.getAttribute("aesKey");
    }

    @GetMapping
    public String lister(Model model, HttpSession session) throws Exception {
        String redirection = redirection(session);
        if (redirection != null) return redirection;
        model.addAttribute("title", "Secrets");
        List<Secret> secrets = service.lister(cle(session));
        List<Projet> projets = projetService.lister();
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
        String redirection = redirection(session);
        if (redirection != null) return redirection;
        if (id != null) {
            model.addAttribute("secret", service.trouverParId(id, cle(session)));
        } else {
            model.addAttribute("secret", new Secret(0, "", "", "", "", null));
        }
        model.addAttribute("projets", projetService.lister());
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
        String redirection = redirection(session);
        if (redirection != null) return redirection;
        Secret s = new Secret(id == null ? 0 : id, titre, type,
                identifiant != null ? identifiant.trim() : "",
                valeur, projetId);
        if (s.getId() == 0) {
            service.ajouter(s, cle(session));
        } else {
            service.modifier(s, cle(session));
        }
        return "redirect:/secrets";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable int id, HttpSession session) throws Exception {
        String redirection = redirection(session);
        if (redirection != null) return redirection;
        service.supprimer(id);
        return "redirect:/secrets";
    }

    @GetMapping("/deverrouiller")
    public String deverrouillerForm(Model model, HttpSession session) {
        if (session != null && session.getAttribute("aesKey") != null) {
            return "redirect:/secrets";
        }
        if (session == null || session.getAttribute("freelance") == null) {
            return "redirect:/login";
        }
        model.addAttribute("title", "Déverrouiller les secrets");
        return "secrets/deverrouiller";
    }

    @PostMapping("/deverrouiller")
    public String deverrouiller(@RequestParam(name = "motDePasse") String motDePasse,
                                Model model, HttpSession session) throws Exception {
        if (session == null || session.getAttribute("freelance") == null) {
            return "redirect:/login";
        }
        if (!coffreService.existe()) {
            model.addAttribute("title", "Déverrouiller les secrets");
            model.addAttribute("erreur", "Aucun mot de passe maître n'est encore configuré.");
            return "secrets/deverrouiller";
        }
        if (!coffreService.ouvrir(motDePasse.toCharArray(), session)) {
            model.addAttribute("title", "Déverrouiller les secrets");
            model.addAttribute("erreur", "Mot de passe maître incorrect.");
            return "secrets/deverrouiller";
        }
        return "redirect:/secrets";
    }
}
