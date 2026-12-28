package model;

import java.time.LocalDateTime;

// Compte freelance : acces a l'application sans cle maitre, apres code recu par email
public class Freelance {

    private int id;
    private String email;
    private String sel;
    private String selCle;
    private String motDePasse;
    private String codeSel;
    private String codeHash;
    private LocalDateTime codeExpire;
    private boolean actif;

    public Freelance() {
    }

    public Freelance(String email, String sel, String selCle, String motDePasse, boolean actif) {
        this.email = email;
        this.sel = sel;
        this.selCle = selCle;
        this.motDePasse = motDePasse;
        this.actif = actif;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getSel() { return sel; }
    public void setSel(String sel) { this.sel = sel; }

    public String getSelCle() { return selCle; }
    public void setSelCle(String selCle) { this.selCle = selCle; }

    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }

    public String getCodeSel() { return codeSel; }
    public void setCodeSel(String codeSel) { this.codeSel = codeSel; }

    public String getCodeHash() { return codeHash; }
    public void setCodeHash(String codeHash) { this.codeHash = codeHash; }

    public LocalDateTime getCodeExpire() { return codeExpire; }
    public void setCodeExpire(LocalDateTime codeExpire) { this.codeExpire = codeExpire; }

    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }
}
