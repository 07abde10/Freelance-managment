package dao;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;

// Le filtre SQL utilise <=> (egalite sure avec NULL) :
// freelance_id <=> NULL designe les donnees du compte maitre.
final class ProprietaireSql {

    private ProprietaireSql() {
    }

    static void set(PreparedStatement ps, int index, Integer proprietaire) throws SQLException {
        if (proprietaire == null) {
            ps.setNull(index, Types.INTEGER);
        } else {
            ps.setInt(index, proprietaire);
        }
    }
}
