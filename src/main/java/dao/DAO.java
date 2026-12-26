package dao;

import java.sql.SQLException;
import java.util.List;

// Les operations CRUD communes a tous les DAO
public interface DAO<T> {

    void ajouter(T objet) throws SQLException;

    void modifier(T objet) throws SQLException;

    void supprimer(int id) throws SQLException;

    T trouverParId(int id) throws SQLException;

    List<T> lister() throws SQLException;
}
