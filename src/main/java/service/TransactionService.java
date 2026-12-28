package service;

import dao.TransactionDAO;
import java.math.BigDecimal;
import java.util.List;
import model.Transaction;

public class TransactionService {

    private TransactionDAO dao = new TransactionDAO();

    public void ajouter(Transaction t, Integer proprietaire) throws Exception {
        verifier(t);
        dao.ajouter(t, proprietaire);
    }

    public void modifier(Transaction t, Integer proprietaire) throws Exception {
        verifier(t);
        dao.modifier(t, proprietaire);
    }

    public void supprimer(int id, Integer proprietaire) throws Exception {
        dao.supprimer(id, proprietaire);
    }

    public Transaction trouverParId(int id, Integer proprietaire) throws Exception {
        return dao.trouverParId(id, proprietaire);
    }

    public List<Transaction> lister(Integer proprietaire) throws Exception {
        return dao.lister(proprietaire);
    }

    public BigDecimal totalRevenus(Integer proprietaire) throws Exception {
        return dao.total("Revenu", proprietaire);
    }

    public BigDecimal totalDepenses(Integer proprietaire) throws Exception {
        return dao.total("Depense", proprietaire);
    }

    public BigDecimal revenusProjet(int projetId, Integer proprietaire) throws Exception {
        return dao.totalProjet("Revenu", projetId, proprietaire);
    }

    public BigDecimal depensesProjet(int projetId, Integer proprietaire) throws Exception {
        return dao.totalProjet("Depense", projetId, proprietaire);
    }

    private void verifier(Transaction t) throws Exception {
        if (t.getMontant().compareTo(BigDecimal.ZERO) <= 0) {
            throw new Exception("Le montant doit être plus grand que 0.");
        }
        if (t.getDate() == null) {
            throw new Exception("La date est obligatoire.");
        }
    }
}
