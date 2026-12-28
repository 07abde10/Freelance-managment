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
        return session != null
                && (session.getAttribute("aesKey") != null || session.getAttribute("freelance") != null);
    }

    @GetMapping
    public String lister(Model model, HttpSession session) throws Exception {
        if (!autorise(session)) return "redirect:/login";
        model.addAttribute("title", "Clients");
        List<Client> clients = service.lister();
        model.addAttribute("clients", clients);
        return "clients/list";
    }

    @GetMapping("/form")
    public String form(@RequestParam(name = "id", required = false) Integer id,
                       Model model, HttpSession session) throws Exception {
        if (!autorise(session)) return "redirect:/login";
        if (id != null) {
            model.addAttribute("client", service.trouverParId(id));
        } else {
            model.addAttribute("client", new Client(0, "", "", ""));
        }
        return "clients/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Client c, HttpSession session) throws Exception {
        if (!autorise(session)) return "redirect:/login";
        if (c.getId() == null || c.getId() == 0) {
            service.ajouter(c);
        } else {
            service.modifier(c);
        }
        return "redirect:/clients";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable int id, HttpSession session) throws Exception {
        if (!autorise(session)) return "redirect:/login";
        service.supprimer(id);
        return "redirect:/clients";
    }
}
