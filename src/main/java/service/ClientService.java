package service;

import dao.ClientDAO;
import java.util.List;
import model.Client;

public class ClientService {

    private ClientDAO dao = new ClientDAO();

    public void ajouter(Client c, Integer proprietaire) throws Exception {
        verifier(c);
        dao.ajouter(c, proprietaire);
    }

    public void modifier(Client c, Integer proprietaire) throws Exception {
        verifier(c);
        dao.modifier(c, proprietaire);
    }

    public void supprimer(int id, Integer proprietaire) throws Exception {
        dao.supprimer(id, proprietaire);
    }

    public Client trouverParId(int id, Integer proprietaire) throws Exception {
        return dao.trouverParId(id, proprietaire);
    }

    public List<Client> lister(Integer proprietaire) throws Exception {
        return dao.lister(proprietaire);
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
