package service;

import dao.CoffreDAO;
import jakarta.servlet.http.HttpSession;
import javax.crypto.AEADBadTagException;
import javax.crypto.SecretKey;
import model.Coffre;
import util.Crypto;

public class CoffreService {

    private CoffreDAO dao = new CoffreDAO();

    public boolean existe() throws Exception {
        return dao.trouver() != null;
    }

    public void creer(char[] motDePasse, HttpSession session) throws Exception {
        if (motDePasse.length < 8) {
            throw new Exception("Le mot de passe doit avoir au moins 8 caractères.");
        }
        String sel = Crypto.genererSel();
        SecretKey key = Crypto.creerCle(motDePasse, sel);
        session.setAttribute("aesKey", key);
        dao.ajouter(new Coffre(sel, Crypto.chiffrer(key, "OK")));
    }

    public boolean ouvrir(char[] motDePasse, HttpSession session) throws Exception {
        Coffre coffre = dao.trouver();
        SecretKey key = Crypto.creerCle(motDePasse, coffre.getSel());
        session.setAttribute("aesKey", key);
        try {
            return Crypto.dechiffrer(key, coffre.getControle()).equals("OK");
        } catch (AEADBadTagException e) {
            session.removeAttribute("aesKey");
            return false;
        }
    }

    public SecretKey getCle(HttpSession session) {
        return (SecretKey) session.getAttribute("aesKey");
    }

    public void deconnexion(HttpSession session) {
        session.removeAttribute("aesKey");
    }
}
