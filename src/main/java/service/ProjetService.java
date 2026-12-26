package service;

import dao.ProjetDAO;
import java.math.BigDecimal;
import java.util.List;
import model.Projet;

public class ProjetService {

    private ProjetDAO dao = new ProjetDAO();

    public void ajouter(Projet p) throws Exception {
        verifier(p);
        dao.ajouter(p);
    }

    public void modifier(Projet p) throws Exception {
        verifier(p);
        dao.modifier(p);
    }

    public void supprimer(int id) throws Exception {
        dao.supprimer(id);
    }

    public Projet trouverParId(int id) throws Exception {
        return dao.trouverParId(id);
    }

    public List<Projet> lister() throws Exception {
        return dao.lister();
    }

    private void verifier(Projet p) throws Exception {
        if (p.getNom().isBlank()) {
            throw new Exception("Le nom du projet est obligatoire.");
        }
        if (p.getBudget().compareTo(BigDecimal.ZERO) < 0) {
            throw new Exception("Le budget ne peut pas être négatif.");
        }
    }
}
