package model;

import java.beans.ConstructorProperties;
import java.math.BigDecimal;
import java.time.LocalDate;

public class Projet {

    private Integer id;
    private String nom;
    private String description;
    private BigDecimal budget;
    private String statut;
    private LocalDate dateLimite; // peut etre null
    private Integer clientId;     // null = pas de client

    @ConstructorProperties({"id", "nom", "description", "budget", "statut", "dateLimite", "clientId"})
    public Projet(Integer id, String nom, String description, BigDecimal budget,
                  String statut, LocalDate dateLimite, Integer clientId) {
        this.id = id;
        this.nom = nom;
        this.description = description;
        this.budget = budget;
        this.statut = statut;
        this.dateLimite = dateLimite;
        this.clientId = clientId;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getBudget() { return budget; }
    public void setBudget(BigDecimal budget) { this.budget = budget; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public LocalDate getDateLimite() { return dateLimite; }
    public void setDateLimite(LocalDate dateLimite) { this.dateLimite = dateLimite; }

    public Integer getClientId() { return clientId; }
    public void setClientId(Integer clientId) { this.clientId = clientId; }

    // utilise par les listes deroulantes
    @Override
    public String toString() {
        return nom;
    }
}
