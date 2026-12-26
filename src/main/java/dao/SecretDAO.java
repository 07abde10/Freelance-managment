package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Secret;
import util.Connexion;

// Ici la valeur est deja chiffree : c'est SecretService qui chiffre et dechiffre
public class SecretDAO implements DAO<Secret> {

    @Override
    public void ajouter(Secret s) throws SQLException {
        String sql = "INSERT INTO secret (titre, type, identifiant, valeur, projet_id) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = Connexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            remplir(ps, s);
            ps.executeUpdate();
        }
    }

    @Override
    public void modifier(Secret s) throws SQLException {
        String sql = "UPDATE secret SET titre = ?, type = ?, identifiant = ?, valeur = ?, "
                + "projet_id = ? WHERE id = ?";
        try (Connection con = Connexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            remplir(ps, s);
            ps.setInt(6, s.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void supprimer(int id) throws SQLException {
        String sql = "DELETE FROM secret WHERE id = ?";
        try (Connection con = Connexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public Secret trouverParId(int id) throws SQLException {
        String sql = "SELECT * FROM secret WHERE id = ?";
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
    public List<Secret> lister() throws SQLException {
        List<Secret> liste = new ArrayList<>();
        String sql = "SELECT * FROM secret ORDER BY titre";
        try (Connection con = Connexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                liste.add(lireLigne(rs));
            }
        }
        return liste;
    }

    private void remplir(PreparedStatement ps, Secret s) throws SQLException {
        ps.setString(1, s.getTitre());
        ps.setString(2, s.getType());
        ps.setString(3, s.getIdentifiant());
        ps.setString(4, s.getValeur());
        ps.setObject(5, s.getProjetId());
    }

    private Secret lireLigne(ResultSet rs) throws SQLException {
        return new Secret(
                rs.getInt("id"),
                rs.getString("titre"),
                rs.getString("type"),
                rs.getString("identifiant"),
                rs.getString("valeur"),
                rs.getObject("projet_id", Integer.class));
    }
}
