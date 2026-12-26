package util;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

public class Crypto {

    private static SecretKey cle;

    public static void setCle(SecretKey nouvelleCle) {
        cle = nouvelleCle;
    }

    public static String genererSel() {
        byte[] sel = new byte[16];
        new SecureRandom().nextBytes(sel);
        return Base64.getEncoder().encodeToString(sel);
    }

    public static SecretKey creerCle(char[] motDePasse, String sel) throws Exception {
        byte[] octetsSel = Base64.getDecoder().decode(sel);
        PBEKeySpec spec = new PBEKeySpec(motDePasse, octetsSel, 600000, 256);
        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        return new SecretKeySpec(factory.generateSecret(spec).getEncoded(), "AES");
    }

    public static String chiffrer(SecretKey key, String texte) throws Exception {
        if (key == null) {
            throw new Exception("Cle de chiffrement non initialisee.");
        }
        byte[] iv = new byte[12];
        new SecureRandom().nextBytes(iv);

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(128, iv));
        byte[] chiffre = cipher.doFinal(texte.getBytes(StandardCharsets.UTF_8));

        byte[] resultat = new byte[iv.length + chiffre.length];
        System.arraycopy(iv, 0, resultat, 0, iv.length);
        System.arraycopy(chiffre, 0, resultat, iv.length, chiffre.length);
        return Base64.getEncoder().encodeToString(resultat);
    }

    public static String dechiffrer(SecretKey key, String texteChiffre) throws Exception {
        if (key == null) {
            throw new Exception("Cle de chiffrement non initialisee.");
        }
        byte[] donnees = Base64.getDecoder().decode(texteChiffre);
        byte[] iv = Arrays.copyOfRange(donnees, 0, 12);
        byte[] chiffre = Arrays.copyOfRange(donnees, 12, donnees.length);

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(128, iv));
        return new String(cipher.doFinal(chiffre), StandardCharsets.UTF_8);
    }

    public static String chiffrer(String texte) throws Exception {
        return chiffrer(cle, texte);
    }

    public static String dechiffrer(String texteChiffre) throws Exception {
        return dechiffrer(cle, texteChiffre);
    }
}
