package ui.web.controllers;

import java.util.List;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import model.Client;
import service.ClientService;

@Controller
@RequestMapping("/clients")
public class ClientController {

    private final ClientService service = new ClientService();

    private boolean autorise(HttpSession session) {
        return Contexte.connecte(session);
    }

    @GetMapping
    public String lister(Model model, HttpSession session) throws Exception {
        if (!autorise(session)) return "redirect:/login";
        Integer proprietaire = Contexte.proprietaire(session);
        model.addAttribute("title", "Clients");
        List<Client> clients = service.lister(proprietaire);
        model.addAttribute("clients", clients);
        return "clients/list";
    }

    @GetMapping("/form")
    public String form(@RequestParam(name = "id", required = false) Integer id,
                       Model model, HttpSession session) throws Exception {
        if (!autorise(session)) return "redirect:/login";
        Integer proprietaire = Contexte.proprietaire(session);
        if (id != null) {
            Client client = service.trouverParId(id, proprietaire);
            if (client == null) return "redirect:/clients";
            model.addAttribute("client", client);
        } else {
            model.addAttribute("client", new Client(0, "", "", ""));
        }
        return "clients/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Client c, HttpSession session) throws Exception {
        if (!autorise(session)) return "redirect:/login";
        Integer proprietaire = Contexte.proprietaire(session);
        if (c.getId() == null || c.getId() == 0) {
            service.ajouter(c, proprietaire);
        } else {
            service.modifier(c, proprietaire);
        }
        return "redirect:/clients";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable int id, HttpSession session) throws Exception {
        if (!autorise(session)) return "redirect:/login";
        service.supprimer(id, Contexte.proprietaire(session));
        return "redirect:/clients";
    }
}
