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
    public void ajouter(Projet p) throws SQLException {
        String sql = "INSERT INTO projet (nom, description, budget, statut, date_limite, client_id) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = Connexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            remplir(ps, p);
            ps.executeUpdate();
        }
    }

    @Override
    public void modifier(Projet p) throws SQLException {
        String sql = "UPDATE projet SET nom = ?, description = ?, budget = ?, statut = ?, "
                + "date_limite = ?, client_id = ? WHERE id = ?";
        try (Connection con = Connexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            remplir(ps, p);
            ps.setInt(7, p.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void supprimer(int id) throws SQLException {
        String sql = "DELETE FROM projet WHERE id = ?";
        try (Connection con = Connexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public Projet trouverParId(int id) throws SQLException {
        String sql = "SELECT * FROM projet WHERE id = ?";
        try (Connection con = Connexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return lireLigne(rs);
            }
            return null;
        }
    }

    @Override
    public List<Projet> lister() throws SQLException {
        List<Projet> liste = new ArrayList<>();
        String sql = "SELECT * FROM projet ORDER BY nom";
        try (Connection con = Connexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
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
