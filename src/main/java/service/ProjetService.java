package service;

import dao.ProjetDAO;
import java.math.BigDecimal;
import java.util.List;
import model.Projet;

public class ProjetService {

    private ProjetDAO dao = new ProjetDAO();

    public void ajouter(Projet p, Integer proprietaire) throws Exception {
        verifier(p);
        dao.ajouter(p, proprietaire);
    }

    public void modifier(Projet p, Integer proprietaire) throws Exception {
        verifier(p);
        dao.modifier(p, proprietaire);
    }

    public void supprimer(int id, Integer proprietaire) throws Exception {
        dao.supprimer(id, proprietaire);
    }

    public Projet trouverParId(int id, Integer proprietaire) throws Exception {
        return dao.trouverParId(id, proprietaire);
    }

    public List<Projet> lister(Integer proprietaire) throws Exception {
        return dao.lister(proprietaire);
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
