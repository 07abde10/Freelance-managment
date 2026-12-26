package service;

import dao.TransactionDAO;
import java.math.BigDecimal;
import java.util.List;
import model.Transaction;

public class TransactionService {

    private TransactionDAO dao = new TransactionDAO();

    public void ajouter(Transaction t) throws Exception {
        verifier(t);
        dao.ajouter(t);
    }

    public void modifier(Transaction t) throws Exception {
        verifier(t);
        dao.modifier(t);
    }

    public void supprimer(int id) throws Exception {
        dao.supprimer(id);
    }

    public Transaction trouverParId(int id) throws Exception {
        return dao.trouverParId(id);
    }

    public List<Transaction> lister() throws Exception {
        return dao.lister();
    }

    public BigDecimal totalRevenus() throws Exception {
        return dao.total("Revenu");
    }

    public BigDecimal totalDepenses() throws Exception {
        return dao.total("Depense");
    }

    public BigDecimal revenusProjet(int projetId) throws Exception {
        return dao.totalProjet("Revenu", projetId);
    }

    public BigDecimal depensesProjet(int projetId) throws Exception {
        return dao.totalProjet("Depense", projetId);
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
