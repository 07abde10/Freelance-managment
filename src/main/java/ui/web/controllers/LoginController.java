package ui.web.controllers;

import java.util.Arrays;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import service.CoffreService;

@Controller
public class LoginController {

    private final CoffreService service = new CoffreService();

    @GetMapping("/")
    public String root(HttpSession session) throws Exception {
        if ((service.existe() && service.getCle(session) != null)
                || session.getAttribute("freelance") != null) {
            return "redirect:/accueil";
        }
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String login(Model model, HttpSession session) throws Exception {
        boolean premierLancement = !service.existe();
        model.addAttribute("premierLancement", premierLancement);
        model.addAttribute("title", "Connexion");
        session.removeAttribute("aesKey");
        session.removeAttribute("freelance");
        session.removeAttribute("freelanceEmail");
        session.removeAttribute("freelanceEnAttente");
        session.removeAttribute("freelanceCleEnAttente");
        return "login";
    }

    @PostMapping("/login")
    public String authentifier(@RequestParam(name = "motDePasse") String motDePasse,
                               @RequestParam(name = "confirmation", required = false) String confirmation,
                               HttpSession session, Model model) throws Exception {
        char[] pwd = motDePasse.toCharArray();

        if (!service.existe()) {
            String confirm = confirmation != null ? confirmation : "";
            if (!Arrays.equals(pwd, confirm.toCharArray())) {
                model.addAttribute("erreur", "Les deux mots de passe sont différents.");
                model.addAttribute("premierLancement", true);
                return "login";
            }
            service.creer(pwd, session);
        } else {
            if (!service.ouvrir(pwd, session)) {
                model.addAttribute("erreur", "Mot de passe incorrect.");
                model.addAttribute("premierLancement", false);
                return "login";
            }
        }
        session.removeAttribute("freelance");
        session.removeAttribute("freelanceEmail");
        session.removeAttribute("freelanceEnAttente");
        session.removeAttribute("freelanceCleEnAttente");
        return "redirect:/accueil";
    }

    @GetMapping("/logout")
    public String deconnexion(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
