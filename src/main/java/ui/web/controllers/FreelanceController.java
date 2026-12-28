package ui.web.controllers;

import jakarta.servlet.http.HttpSession;
import javax.crypto.SecretKey;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import model.Freelance;
import service.FreelanceService;

@Controller
public class FreelanceController {

    private static final Logger log = LoggerFactory.getLogger(FreelanceController.class);
    private static final String SESSION_ATTENTE = "freelanceEnAttente";
    private static final String SESSION_CLE_ATTENTE = "freelanceCleEnAttente";

    private final FreelanceService service = new FreelanceService();
    private final ObjectProvider<JavaMailSender> mailSenders;
    private final String mailFrom;

    public FreelanceController(ObjectProvider<JavaMailSender> mailSenders,
                               @Value("${spring.mail.username:}") String mailUsername,
                               @Value("${app.mail.from:}") String mailFrom) {
        this.mailSenders = mailSenders;
        this.mailFrom = (mailFrom != null && !mailFrom.isBlank()) ? mailFrom
                : ((mailUsername != null && !mailUsername.isBlank()) ? mailUsername : "no-reply@freelance.local");
    }

    @GetMapping("/freelance")
    public String form(Model model) {
        model.addAttribute("title", "Accès freelance");
        return "freelance/form";
    }

    @PostMapping("/freelance")
    public String demanderCode(@RequestParam(name = "email") String email,
                               @RequestParam(name = "motDePasse") String motDePasse,
                               HttpSession session, RedirectAttributes redirect, Model model)
            throws Exception {
        try {
            FreelanceService.CodeEnvoye envoi = service.demanderCode(email, motDePasse);
            boolean envoye = envoyerCode(envoi.email(), envoi.code());
            session.setAttribute(SESSION_ATTENTE, envoi.email());
            session.setAttribute(SESSION_CLE_ATTENTE, envoi.cleDonnees());
            redirect.addFlashAttribute("info", envoye
                    ? "Un code d'accès a été envoyé à " + envoi.email() + "."
                    : "SMTP n'est pas configuré : le code a été écrit dans les logs de l'application.");
            return "redirect:/freelance/verifier";
        } catch (IllegalArgumentException e) {
            model.addAttribute("title", "Accès freelance");
            model.addAttribute("erreur", e.getMessage());
            model.addAttribute("email", email);
            return "freelance/form";
        }
    }

    @GetMapping("/freelance/verifier")
    public String verifierForm(Model model, HttpSession session) {
        String email = (String) session.getAttribute(SESSION_ATTENTE);
        if (email == null) {
            return "redirect:/freelance";
        }
        model.addAttribute("title", "Code d'accès");
        model.addAttribute("email", email);
        return "freelance/verifier";
    }

    @PostMapping("/freelance/verifier")
    public String verifierCode(@RequestParam(name = "code") String code,
                               Model model, HttpSession session) throws Exception {
        String email = (String) session.getAttribute(SESSION_ATTENTE);
        if (email == null) {
            return "redirect:/freelance";
        }
        SecretKey cleEnAttente = (SecretKey) session.getAttribute(SESSION_CLE_ATTENTE);
        if (cleEnAttente == null) {
            model.addAttribute("title", "Code d'accès");
            model.addAttribute("email", email);
            model.addAttribute("erreur", "Session expirée. Demandez un nouveau code.");
            return "freelance/verifier";
        }
        String codeNettoye = code != null ? code.trim() : "";
        if (!service.formatCodeValide(codeNettoye)) {
            model.addAttribute("title", "Code d'accès");
            model.addAttribute("email", email);
            model.addAttribute("erreur",
                    "Format attendu : Freelancer + 3 chiffres + 1 symbole (ex. Freelancer482!).");
            return "freelance/verifier";
        }
        if (!service.verifierCode(email, codeNettoye)) {
            model.addAttribute("title", "Code d'accès");
            model.addAttribute("email", email);
            model.addAttribute("erreur", "Code incorrect ou expiré. Demandez un nouveau code.");
            return "freelance/verifier";
        }
        Freelance f = service.trouverParEmail(email);
        session.removeAttribute(SESSION_ATTENTE);
        session.removeAttribute(SESSION_CLE_ATTENTE);
        session.setAttribute("aesKey", cleEnAttente);
        session.setAttribute("freelance", f.getId());
        session.setAttribute("freelanceEmail", f.getEmail());
        return "redirect:/accueil";
    }

    private boolean envoyerCode(String email, String code) {
        JavaMailSender sender = mailSenders.getIfAvailable();
        if (sender == null) {
            log.info("[ACCÈS FREELANCE] SMTP non configuré — code pour {} : {}", email, code);
            return false;
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(mailFrom);
            message.setTo(email);
            message.setSubject("Votre code d'accès Freelance Manager");
            message.setText("Bonjour,\n\n"
                    + "Votre code d'accès freelance est : " + code + "\n\n"
                    + "Saisissez-le sur la page de vérification. Il est valable 15 minutes.\n\n"
                    + "Si vous n'êtes pas à l'origine de cette demande, ignorez cet email.");
            sender.send(message);
            log.info("[ACCÈS FREELANCE] Code envoyé par email à {}", email);
            return true;
        } catch (Exception e) {
            log.warn("[ACCÈS FREELANCE] Envoi email impossible pour {} — code : {}",
                    email, code, e);
            return false;
        }
    }
}
