package dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.Transaction;
import util.Connexion;

public class TransactionDAO implements DAO<Transaction> {

    @Override
    public void ajouter(Transaction t) throws SQLException {
        String sql = "INSERT INTO transactions (type, montant, date_transaction, description, projet_id) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = Connexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            remplir(ps, t);
            ps.executeUpdate();
        }
    }

    @Override
    public void modifier(Transaction t) throws SQLException {
        String sql = "UPDATE transactions SET type = ?, montant = ?, date_transaction = ?, "
                + "description = ?, projet_id = ? WHERE id = ?";
        try (Connection con = Connexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            remplir(ps, t);
            ps.setInt(6, t.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void supprimer(int id) throws SQLException {
        String sql = "DELETE FROM transactions WHERE id = ?";
        try (Connection con = Connexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public Transaction trouverParId(int id) throws SQLException {
        String sql = "SELECT * FROM transactions WHERE id = ?";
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
    public List<Transaction> lister() throws SQLException {
        List<Transaction> liste = new ArrayList<>();
        String sql = "SELECT * FROM transactions ORDER BY date_transaction DESC, id DESC";
        try (Connection con = Connexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                liste.add(lireLigne(rs));
            }
        }
        return liste;
    }

    // Total de tous les revenus ou de toutes les depenses
    public BigDecimal total(String type) throws SQLException {
        String sql = "SELECT COALESCE(SUM(montant), 0) FROM transactions WHERE type = ?";
        try (Connection con = Connexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, type);
            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getBigDecimal(1);
        }
    }

    // La meme chose pour un seul projet
    public BigDecimal totalProjet(String type, int projetId) throws SQLException {
        String sql = "SELECT COALESCE(SUM(montant), 0) FROM transactions WHERE type = ? AND projet_id = ?";
        try (Connection con = Connexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, type);
            ps.setInt(2, projetId);
            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getBigDecimal(1);
        }
    }

    private void remplir(PreparedStatement ps, Transaction t) throws SQLException {
        ps.setString(1, t.getType());
        ps.setBigDecimal(2, t.getMontant());
        ps.setObject(3, t.getDate());
        ps.setString(4, t.getDescription());
        ps.setObject(5, t.getProjetId());
    }

    private Transaction lireLigne(ResultSet rs) throws SQLException {
        return new Transaction(
                rs.getInt("id"),
                rs.getString("type"),
                rs.getBigDecimal("montant"),
                rs.getObject("date_transaction", LocalDate.class),
                rs.getString("description"),
                rs.getObject("projet_id", Integer.class));
    }
}
