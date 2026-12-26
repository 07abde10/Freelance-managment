package model;

// Sert a verifier le mot de passe maitre (on ne stocke jamais le mot de passe)
public class Coffre {

    private String sel;
    private String controle; // le mot "OK" chiffre

    public Coffre(String sel, String controle) {
        this.sel = sel;
        this.controle = controle;
    }

    public String getSel() { return sel; }

    public String getControle() { return controle; }
}
