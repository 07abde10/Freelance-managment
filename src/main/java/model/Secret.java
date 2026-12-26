package model;

import java.beans.ConstructorProperties;

public class Secret {

    private Integer id;
    private String titre;
    private String type; // mot de passe, cle API...
    private String identifiant;
    private String valeur;
    private Integer projetId; // null = pas lie a un projet

    @ConstructorProperties({"id", "titre", "type", "identifiant", "valeur", "projetId"})
    public Secret(Integer id, String titre, String type, String identifiant,
                  String valeur, Integer projetId) {
        this.id = id;
        this.titre = titre;
        this.type = type;
        this.identifiant = identifiant;
        this.valeur = valeur;
        this.projetId = projetId;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getIdentifiant() { return identifiant; }
    public void setIdentifiant(String identifiant) { this.identifiant = identifiant; }

    public String getValeur() { return valeur; }
    public void setValeur(String valeur) { this.valeur = valeur; }

    public Integer getProjetId() { return projetId; }
    public void setProjetId(Integer projetId) { this.projetId = projetId; }
}
