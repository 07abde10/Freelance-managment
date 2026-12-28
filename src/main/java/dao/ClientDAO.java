package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Client;
import util.Connexion;

public class ClientDAO implements DAO<Client> {

    @Override
    public void ajouter(Client c, Integer proprietaire) throws SQLException {
        String sql = "INSERT INTO client (nom, email, telephone, freelance_id) VALUES (?, ?, ?, ?)";
        try (Connection con = Connexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getNom());
            ps.setString(2, c.getEmail());
            ps.setString(3, c.getTelephone());
            ProprietaireSql.set(ps, 4, proprietaire);
            ps.executeUpdate();
        }
    }

    @Override
    public void modifier(Client c, Integer proprietaire) throws SQLException {
        String sql = "UPDATE client SET nom = ?, email = ?, telephone = ? "
                + "WHERE id = ? AND freelance_id <=> ?";
        try (Connection con = Connexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getNom());
            ps.setString(2, c.getEmail());
            ps.setString(3, c.getTelephone());
            ps.setInt(4, c.getId());
            ProprietaireSql.set(ps, 5, proprietaire);
            ps.executeUpdate();
        }
    }

    @Override
    public void supprimer(int id, Integer proprietaire) throws SQLException {
        String sql = "DELETE FROM client WHERE id = ? AND freelance_id <=> ?";
        try (Connection con = Connexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ProprietaireSql.set(ps, 2, proprietaire);
            ps.executeUpdate();
        }
    }

    @Override
    public Client trouverParId(int id, Integer proprietaire) throws SQLException {
        String sql = "SELECT * FROM client WHERE id = ? AND freelance_id <=> ?";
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
    public List<Client> lister(Integer proprietaire) throws SQLException {
        List<Client> liste = new ArrayList<>();
        String sql = "SELECT * FROM client WHERE freelance_id <=> ? ORDER BY nom";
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

    // Transforme une ligne de la table en objet
    private Client lireLigne(ResultSet rs) throws SQLException {
        return new Client(
                rs.getInt("id"),
                rs.getString("nom"),
                rs.getString("email"),
                rs.getString("telephone"));
    }
}
