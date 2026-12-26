package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import model.Coffre;
import util.Connexion;

// Pas de CRUD complet ici : il y a une seule ligne, creee au premier lancement
public class CoffreDAO {

    public void ajouter(Coffre c) throws SQLException {
        String sql = "INSERT INTO coffre (id, sel, controle) VALUES (1, ?, ?)";
        try (Connection con = Connexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getSel());
            ps.setString(2, c.getControle());
            ps.executeUpdate();
        }
    }

    // Retourne null si le mot de passe maitre n'est pas encore cree
    public Coffre trouver() throws SQLException {
        String sql = "SELECT * FROM coffre WHERE id = 1";
        try (Connection con = Connexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Coffre(rs.getString("sel"), rs.getString("controle"));
            }
            return null;
        }
    }
}
