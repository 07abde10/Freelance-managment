package dao;

import java.sql.SQLException;
import java.util.List;

// Les operations CRUD communes a tous les DAO.
// proprietaire = null pour le compte maitre, sinon l'id du compte freelance.
public interface DAO<T> {

    void ajouter(T objet, Integer proprietaire) throws SQLException;

    void modifier(T objet, Integer proprietaire) throws SQLException;

    void supprimer(int id, Integer proprietaire) throws SQLException;

    T trouverParId(int id, Integer proprietaire) throws SQLException;

    List<T> lister(Integer proprietaire) throws SQLException;
}
