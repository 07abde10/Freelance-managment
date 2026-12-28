package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import model.Freelance;
import util.Connexion;

public class FreelanceDAO {

    public Freelance trouverParEmail(String email) throws SQLException {
        String sql = "SELECT * FROM freelance WHERE email = ?";
        try (Connection con = Connexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return map(rs);
                }
                return null;
            }
        }
    }

    public void ajouter(Freelance f) throws SQLException {
        String sql = "INSERT INTO freelance (email, sel, sel_cle, mot_de_passe, actif) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = Connexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, f.getEmail());
            ps.setString(2, f.getSel());
            ps.setString(3, f.getSelCle());
            ps.setString(4, f.getMotDePasse());
            ps.setBoolean(5, f.isActif());
            ps.executeUpdate();
        }
    }

    public void enregistrerCode(int id, String codeSel, String codeHash, LocalDateTime codeExpire)
            throws SQLException {
        String sql = "UPDATE freelance SET code_sel = ?, code_hash = ?, code_expire = ? WHERE id = ?";
        try (Connection con = Connexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codeSel);
            ps.setString(2, codeHash);
            ps.setTimestamp(3, Timestamp.valueOf(codeExpire));
            ps.setInt(4, id);
            ps.executeUpdate();
        }
    }

    public void activer(int id) throws SQLException {
        String sql = "UPDATE freelance SET actif = 1, code_sel = NULL, code_hash = NULL, "
                + "code_expire = NULL WHERE id = ?";
        try (Connection con = Connexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private Freelance map(ResultSet rs) throws SQLException {
        Freelance f = new Freelance();
        f.setId(rs.getInt("id"));
        f.setEmail(rs.getString("email"));
        f.setSel(rs.getString("sel"));
        f.setSelCle(rs.getString("sel_cle"));
        f.setMotDePasse(rs.getString("mot_de_passe"));
        f.setCodeSel(rs.getString("code_sel"));
        f.setCodeHash(rs.getString("code_hash"));
        Timestamp expire = rs.getTimestamp("code_expire");
        if (expire != null) {
            f.setCodeExpire(expire.toLocalDateTime());
        }
        f.setActif(rs.getBoolean("actif"));
        return f;
    }
}
