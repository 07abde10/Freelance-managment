package model;

import java.beans.ConstructorProperties;
import java.math.BigDecimal;
import java.time.LocalDate;

public class Transaction {

    private Integer id;
    private String type; // "Revenu" ou "Depense"
    private BigDecimal montant;
    private LocalDate date;
    private String description;
    private Integer projetId; // null = pas lie a un projet

    @ConstructorProperties({"id", "type", "montant", "date", "description", "projetId"})
    public Transaction(Integer id, String type, BigDecimal montant, LocalDate date,
                       String description, Integer projetId) {
        this.id = id;
        this.type = type;
        this.montant = montant;
        this.date = date;
        this.description = description;
        this.projetId = projetId;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public BigDecimal getMontant() { return montant; }
    public void setMontant(BigDecimal montant) { this.montant = montant; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Integer getProjetId() { return projetId; }
    public void setProjetId(Integer projetId) { this.projetId = projetId; }
}
