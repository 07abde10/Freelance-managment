package model;

import java.beans.ConstructorProperties;

public class Client {

    private Integer id;
    private String nom;
    private String email;
    private String telephone;

    @ConstructorProperties({"id", "nom", "email", "telephone"})
    public Client(Integer id, String nom, String email, String telephone) {
        this.id = id;
        this.nom = nom;
        this.email = email;
        this.telephone = telephone;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    // utilise par les listes deroulantes
    @Override
    public String toString() {
        return nom;
    }
}
