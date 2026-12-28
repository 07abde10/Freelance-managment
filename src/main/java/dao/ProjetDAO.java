package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.Projet;
import util.Connexion;

public class ProjetDAO implements DAO<Projet> {

    @Override
    public void ajouter(Projet p, Integer proprietaire) throws SQLException {
        String sql = "INSERT INTO projet (nom, description, budget, statut, date_limite, client_id, freelance_id) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = Connexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            remplir(ps, p);
            ProprietaireSql.set(ps, 7, proprietaire);
            ps.executeUpdate();
        }
    }

    @Override
    public void modifier(Projet p, Integer proprietaire) throws SQLException {
        String sql = "UPDATE projet SET nom = ?, description = ?, budget = ?, statut = ?, "
                + "date_limite = ?, client_id = ? WHERE id = ? AND freelance_id <=> ?";
        try (Connection con = Connexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            remplir(ps, p);
            ps.setInt(7, p.getId());
            ProprietaireSql.set(ps, 8, proprietaire);
            ps.executeUpdate();
        }
    }

    @Override
    public void supprimer(int id, Integer proprietaire) throws SQLException {
        String sql = "DELETE FROM projet WHERE id = ? AND freelance_id <=> ?";
        try (Connection con = Connexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ProprietaireSql.set(ps, 2, proprietaire);
            ps.executeUpdate();
        }
    }

    @Override
    public Projet trouverParId(int id, Integer proprietaire) throws SQLException {
        String sql = "SELECT * FROM projet WHERE id = ? AND freelance_id <=> ?";
        try (Connection con = Connexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ProprietaireSql.set(ps, 2, proprietaire);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return lireLigne(rs);
            }
            return null;
        }
    }

    @Override
    public List<Projet> lister(Integer proprietaire) throws SQLException {
        List<Projet> liste = new ArrayList<>();
        String sql = "SELECT * FROM projet WHERE freelance_id <=> ? ORDER BY nom";
        try (Connection con = Connexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ProprietaireSql.set(ps, 1, proprietaire);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                liste.add(lireLigne(rs));
            }
        }
        return liste;
    }

    // Les 6 premiers parametres sont les memes pour INSERT et UPDATE
    private void remplir(PreparedStatement ps, Projet p) throws SQLException {
        ps.setString(1, p.getNom());
        ps.setString(2, p.getDescription());
        ps.setBigDecimal(3, p.getBudget());
        ps.setString(4, p.getStatut());
        ps.setObject(5, p.getDateLimite());
        ps.setObject(6, p.getClientId());
    }

    private Projet lireLigne(ResultSet rs) throws SQLException {
        return new Projet(
                rs.getInt("id"),
                rs.getString("nom"),
                rs.getString("description"),
                rs.getBigDecimal("budget"),
                rs.getString("statut"),
                rs.getObject("date_limite", LocalDate.class),
                rs.getObject("client_id", Integer.class));
    }
}
