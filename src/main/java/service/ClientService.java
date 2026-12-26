package service;

import dao.ClientDAO;
import java.util.List;
import model.Client;

public class ClientService {

    private ClientDAO dao = new ClientDAO();

    public void ajouter(Client c) throws Exception {
        verifier(c);
        dao.ajouter(c);
    }

    public void modifier(Client c) throws Exception {
        verifier(c);
        dao.modifier(c);
    }

    public void supprimer(int id) throws Exception {
        dao.supprimer(id);
    }

    public Client trouverParId(int id) throws Exception {
        return dao.trouverParId(id);
    }

    public List<Client> lister() throws Exception {
        return dao.lister();
    }

    private void verifier(Client c) throws Exception {
        if (c.getNom().isBlank()) {
            throw new Exception("Le nom du client est obligatoire.");
        }
        if (!c.getEmail().isBlank() && !c.getEmail().contains("@")) {
            throw new Exception("L'email n'est pas valide.");
        }
    }
}
