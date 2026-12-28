package service;

import dao.FreelanceDAO;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.regex.Pattern;
import javax.crypto.SecretKey;
import model.Freelance;
import util.Crypto;

public class FreelanceService {

    private static final Pattern FORMAT_EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final Pattern FORMAT_CODE = Pattern.compile("^Freelancer\\d{3}[!@#$%&*?]$");
    private static final String SYMBOLES = "!@#$%&*?";
    private static final int VALIDITE_MINUTES = 15;

    private final FreelanceDAO dao = new FreelanceDAO();
    private final SecureRandom random = new SecureRandom();

    // La cle de donnees est derivee du mot de passe + sel_cle du compte.
    // Elle n'est jamais stockee en clair et dechiffre uniquement les secrets du compte.
    public record CodeEnvoye(String email, String code, SecretKey cleDonnees) {
    }

    public String normaliserEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }

    public boolean formatCodeValide(String code) {
        return code != null && FORMAT_CODE.matcher(code.trim()).matches();
    }

    public CodeEnvoye demanderCode(String email, String motDePasse) throws Exception {
        String emailNormalise = normaliserEmail(email);
        if (!FORMAT_EMAIL.matcher(emailNormalise).matches()) {
            throw new IllegalArgumentException("Adresse email invalide.");
        }
        if (motDePasse == null || motDePasse.length() < 8) {
            throw new IllegalArgumentException("Le mot de passe doit avoir au moins 8 caractères.");
        }

        Freelance f = dao.trouverParEmail(emailNormalise);
        if (f == null) {
            String sel = Crypto.genererSel();
            String selCle = Crypto.genererSel();
            dao.ajouter(new Freelance(emailNormalise, sel, selCle, hacher(motDePasse, sel), false));
            f = dao.trouverParEmail(emailNormalise);
        } else if (!verifier(motDePasse, f.getSel(), f.getMotDePasse())) {
            throw new IllegalArgumentException("Email ou mot de passe incorrect.");
        }

        SecretKey cleDonnees = Crypto.creerCle(motDePasse.toCharArray(), f.getSelCle());
        String code = genererCode();
        String codeSel = Crypto.genererSel();
        dao.enregistrerCode(f.getId(), codeSel, hacher(code, codeSel),
                LocalDateTime.now().plusMinutes(VALIDITE_MINUTES));
        return new CodeEnvoye(emailNormalise, code, cleDonnees);
    }

    public boolean verifierCode(String email, String code) throws Exception {
        String emailNormalise = normaliserEmail(email);
        if (!formatCodeValide(code)) {
            return false;
        }
        Freelance f = dao.trouverParEmail(emailNormalise);
        if (f == null || f.getCodeHash() == null || f.getCodeSel() == null
                || f.getCodeExpire() == null) {
            return false;
        }
        if (f.getCodeExpire().isBefore(LocalDateTime.now())) {
            return false;
        }
        if (!verifier(code.trim(), f.getCodeSel(), f.getCodeHash())) {
            return false;
        }
        dao.activer(f.getId());
        return true;
    }

    public Freelance trouverParEmail(String email) throws Exception {
        return dao.trouverParEmail(normaliserEmail(email));
    }

    private String genererCode() {
        int chiffres = random.nextInt(1000);
        char symbole = SYMBOLES.charAt(random.nextInt(SYMBOLES.length()));
        return String.format("Freelancer%03d%c", chiffres, symbole);
    }

    private String hacher(String valeur, String sel) throws Exception {
        byte[] octets = Crypto.creerCle(valeur.toCharArray(), sel).getEncoded();
        return Base64.getEncoder().encodeToString(octets);
    }

    private boolean verifier(String valeur, String sel, String hashAttendu) throws Exception {
        byte[] calcule = Crypto.creerCle(valeur.toCharArray(), sel).getEncoded();
        byte[] attendu = Base64.getDecoder().decode(hashAttendu);
        return MessageDigest.isEqual(calcule, attendu);
    }
}
