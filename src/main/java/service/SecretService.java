package service;

import dao.SecretDAO;
import java.util.List;
import javax.crypto.SecretKey;
import model.Secret;
import util.Crypto;

public class SecretService {

    private SecretDAO dao = new SecretDAO();

    public void ajouter(Secret s, SecretKey key, Integer proprietaire) throws Exception {
        verifier(s);
        dao.ajouter(copieChiffree(s, key), proprietaire);
    }

    public void modifier(Secret s, SecretKey key, Integer proprietaire) throws Exception {
        verifier(s);
        dao.modifier(copieChiffree(s, key), proprietaire);
    }

    public void supprimer(int id, Integer proprietaire) throws Exception {
        dao.supprimer(id, proprietaire);
    }

    public Secret trouverParId(int id, SecretKey key, Integer proprietaire) throws Exception {
        Secret s = dao.trouverParId(id, proprietaire);
        if (s != null) {
            s.setValeur(Crypto.dechiffrer(key, s.getValeur()));
        }
        return s;
    }

    public List<Secret> lister(SecretKey key, Integer proprietaire) throws Exception {
        List<Secret> liste = dao.lister(proprietaire);
        for (Secret s : liste) {
            s.setValeur(Crypto.dechiffrer(key, s.getValeur()));
        }
        return liste;
    }

    private Secret copieChiffree(Secret s, SecretKey key) throws Exception {
        return new Secret(s.getId(), s.getTitre(), s.getType(), s.getIdentifiant(),
                Crypto.chiffrer(key, s.getValeur()), s.getProjetId());
    }

    private void verifier(Secret s) throws Exception {
        if (s.getTitre().isBlank()) {
            throw new Exception("Le titre est obligatoire.");
        }
        if (s.getValeur().isEmpty()) {
            throw new Exception("La valeur du secret est obligatoire.");
        }
    }
}
