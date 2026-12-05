package sn.isi.biblio.dao;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Category;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Implémentation JDBC de CategoryDao.
 * Tout le SQL concernant la table "category" est ici (et nulle part ailleurs).
 */
public class CategoryDaoImpl implements CategoryDao {

    // ------------------------------------------------------------------
    // 1. save : INSERT d'une nouvelle catégorie
    // ------------------------------------------------------------------
    @Override
    public Category save(Category c) {
        // Le ? est un paramètre : on ne concatène JAMAIS la saisie dans le SQL.
        // On n'insère pas l'id : PostgreSQL le génère (SERIAL).
        String sql = "INSERT INTO category (label) VALUES (?)";

        // try-with-resources : la connexion et le statement sont fermés automatiquement.
        // RETURN_GENERATED_KEYS demande à JDBC de nous rendre l'id créé.
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, c.getLabel()); // remplit le 1er ? avec le libellé
            ps.executeUpdate();            // exécute l'INSERT

            // On lit l'id généré par la base et on le met dans l'objet
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    c.setId(keys.getInt(1));
                }
            }
            return c; // l'objet est maintenant complet (avec son id)

        } catch (SQLException e) {
            // On transforme l'exception SQL en DaoException (non vérifiée).
            // Cause fréquente : libellé déjà existant (contrainte UNIQUE).
            throw new DaoException("Impossible d'ajouter la catégorie (libellé déjà utilisé ?)", e);
        }
    }

    // ------------------------------------------------------------------
    // 2. findById : SELECT d'une seule ligne
    // ------------------------------------------------------------------
    @Override
    public Optional<Category> findById(Integer id) {
        String sql = "SELECT id, label FROM category WHERE id = ?";

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            ps.setInt(1, id); // remplit le ? avec l'id cherché

            // executeQuery() sert aux SELECT : il renvoie un ResultSet
            try (ResultSet rs = ps.executeQuery()) {
                // rs.next() est vrai s'il y a une ligne.
                // Optional évite de renvoyer null : l'appelant doit gérer "introuvable".
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }

        } catch (SQLException e) {
            throw new DaoException("Recherche de la catégorie impossible", e);
        }
    }

    // ------------------------------------------------------------------
    // 3. findAll : SELECT de toutes les lignes
    // ------------------------------------------------------------------
    @Override
    public List<Category> findAll() {
        // Pas de ? ici : aucune saisie utilisateur dans la requête.
        String sql = "SELECT id, label FROM category ORDER BY label";
        List<Category> result = new ArrayList<>();

        // Ici ps et rs sont tous deux dans le try, car il n'y a pas de paramètre à remplir.
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            // rs.next() passe à la ligne suivante, tant qu'il y en a
            while (rs.next()) {
                result.add(mapRow(rs)); // ligne -> objet Category
            }
            return result;

        } catch (SQLException e) {
            throw new DaoException("Lecture des catégories impossible", e);
        }
    }

    // ------------------------------------------------------------------
    // 4. update : UPDATE d'une catégorie existante
    // ------------------------------------------------------------------
    @Override
    public boolean update(Category c) {
        String sql = "UPDATE category SET label = ? WHERE id = ?";

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            // Les ? sont numérotés dans l'ORDRE où ils apparaissent dans le SQL
            ps.setString(1, c.getLabel()); // 1er ? : label
            ps.setInt(2, c.getId());       // 2e ? : id

            // executeUpdate renvoie le nombre de lignes modifiées.
            // > 0 : la catégorie existait et a été modifiée. 0 : id introuvable.
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DaoException("Modification de la catégorie impossible", e);
        }
    }

    // ------------------------------------------------------------------
    // 5. deleteById : DELETE
    // ------------------------------------------------------------------
    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM category WHERE id = ?";

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            ps.setInt(1, id);
            // true si une ligne a été supprimée.
            // La règle "refuser si la catégorie contient des livres" sera dans le SERVICE
            // (on utilisera countBooks avant d'appeler cette méthode).
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DaoException("Suppression de la catégorie impossible", e);
        }
    }

    // ------------------------------------------------------------------
    // 6. countBooks : nombre de livres d'une catégorie
    // ------------------------------------------------------------------
    @Override
    public int countBooks(int categoryId) {
        String sql = "SELECT COUNT(*) FROM book WHERE category_id = ?";

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            ps.setInt(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();            // COUNT(*) renvoie toujours UNE ligne
                return rs.getInt(1);  // on lit la 1re colonne (le total)
            }

        } catch (SQLException e) {
            throw new DaoException("Comptage des livres impossible", e);
        }
    }

    // ------------------------------------------------------------------
    // 7. findAllWithBookCount : chaque catégorie avec son nombre de livres
    // ------------------------------------------------------------------
    @Override
    public Map<Category, Integer> findAllWithBookCount() {
        // LEFT JOIN : garde TOUTES les catégories, même celles sans livre
        // COUNT(b.id) : compte les livres (0 si aucun)
        // GROUP BY : une ligne par catégorie
        String sql = "SELECT c.id, c.label, COUNT(b.id) AS nb "
                + "FROM category c LEFT JOIN book b ON b.category_id = c.id "
                + "GROUP BY c.id, c.label ORDER BY c.label";

        // LinkedHashMap garde l'ordre d'insertion (donc l'ordre alphabétique)
        Map<Category, Integer> result = new LinkedHashMap<>();

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                // clé = la catégorie, valeur = son nombre de livres (colonne "nb")
                result.put(mapRow(rs), rs.getInt("nb"));
            }
            return result;

        } catch (SQLException e) {
            throw new DaoException("Lecture des catégories impossible", e);
        }
    }

    // ------------------------------------------------------------------
    // mapRow : transforme la ligne COURANTE du ResultSet en objet Category
    // (méthode privée : détail interne, évite de répéter ce code partout)
    // ------------------------------------------------------------------
    private Category mapRow(ResultSet rs) throws SQLException {
        // Les noms entre guillemets sont ceux des COLONNES SQL
        return new Category(rs.getInt("id"), rs.getString("label"));
    }

}