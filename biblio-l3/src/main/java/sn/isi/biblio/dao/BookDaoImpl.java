package sn.isi.biblio.dao;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Author;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.model.Category;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BookDaoImpl implements BookDao {

    // Requête de base : UN SEUL JOIN pour récupérer livre + catégorie + auteur (règle 8)
    private static final String SELECT_JOIN =
            "SELECT b.id, b.isbn, b.title, b.publication_year, b.publisher, b.page_count, "
                    + "b.total_copies, b.available_copies, "
                    + "c.id AS cat_id, c.label AS cat_label, "
                    + "a.id AS auth_id, a.last_name, a.first_name, a.nationality "
                    + "FROM book b "
                    + "JOIN category c ON c.id = b.category_id "
                    + "JOIN author a ON a.id = b.author_id ";

    @Override
    public Book save(Book b) {
        String sql = "INSERT INTO book (isbn, title, publication_year, publisher, page_count, "
                + "total_copies, available_copies, category_id, author_id) VALUES (?,?,?,?,?,?,?,?,?)";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, b.getIsbn());
            ps.setString(2, b.getTitle());
            ps.setInt(3, b.getPublicationYear());
            ps.setString(4, b.getPublisher());
            ps.setInt(5, b.getPageCount());
            ps.setInt(6, b.getTotalCopies());
            ps.setInt(7, b.getAvailableCopies());
            ps.setInt(8, b.getCategory().getId());
            ps.setInt(9, b.getAuthor().getId());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    b.setId(keys.getInt(1));
                }
            }
            return b;
        } catch (SQLException e) {
            throw new DaoException("Impossible d'ajouter le livre (ISBN déjà utilisé ?)", e);
        }
    }

    @Override
    public Optional<Book> findById(Integer id) {
        return queryList(SELECT_JOIN + "WHERE b.id = ?", ps -> ps.setInt(1, id))
                .stream().findFirst();
    }

    @Override
    public List<Book> findAll() {
        return queryList(SELECT_JOIN + "ORDER BY b.title", ps -> { });
    }

    @Override
    public boolean update(Book b) {
        String sql = "UPDATE book SET isbn=?, title=?, publication_year=?, publisher=?, page_count=?, "
                + "total_copies=?, available_copies=?, category_id=?, author_id=? WHERE id=?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, b.getIsbn());
            ps.setString(2, b.getTitle());
            ps.setInt(3, b.getPublicationYear());
            ps.setString(4, b.getPublisher());
            ps.setInt(5, b.getPageCount());
            ps.setInt(6, b.getTotalCopies());
            ps.setInt(7, b.getAvailableCopies());
            ps.setInt(8, b.getCategory().getId());
            ps.setInt(9, b.getAuthor().getId());
            ps.setInt(10, b.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Modification du livre impossible", e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM book WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Suppression du livre impossible", e);
        }
    }

    @Override
    public List<Book> findByTitle(String keyword) {
        return queryList(SELECT_JOIN + "WHERE b.title ILIKE ? ORDER BY b.title",
                ps -> ps.setString(1, "%" + keyword + "%"));
    }

    @Override
    public Optional<Book> findByIsbn(String isbn) {
        return queryList(SELECT_JOIN + "WHERE b.isbn = ?", ps -> ps.setString(1, isbn))
                .stream().findFirst();
    }

    @Override
    public List<Book> findByAuthorName(String keyword) {
        return queryList(SELECT_JOIN + "WHERE a.last_name ILIKE ? OR a.first_name ILIKE ? ORDER BY b.title",
                ps -> {
                    ps.setString(1, "%" + keyword + "%");
                    ps.setString(2, "%" + keyword + "%");
                });
    }

    @Override
    public List<Book> findByCategoryLabel(String keyword) {
        return queryList(SELECT_JOIN + "WHERE c.label ILIKE ? ORDER BY b.title",
                ps -> ps.setString(1, "%" + keyword + "%"));
    }

    @Override
    public List<Book> findByAuthorId(int authorId) {
        return queryList(SELECT_JOIN + "WHERE b.author_id = ? ORDER BY b.title",
                ps -> ps.setInt(1, authorId));
    }

    // Bonus : pagination avec LIMIT / OFFSET (page commence à 1)
    @Override
    public List<Book> findPage(int page, int pageSize) {
        return queryList(SELECT_JOIN + "ORDER BY b.title LIMIT ? OFFSET ?", ps -> {
            ps.setInt(1, pageSize);
            ps.setInt(2, (page - 1) * pageSize);
        });
    }

    // ---------- Méthodes pour les TRANSACTIONS : la Connection vient de l'extérieur ----------

    // FOR UPDATE verrouille la ligne : deux emprunts simultanés du dernier exemplaire sont sérialisés
    @Override
    public Optional<Book> findByIdForUpdate(Connection cnx, int bookId) {
        String sql = SELECT_JOIN + "WHERE b.id = ? FOR UPDATE OF b";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Lecture du livre impossible", e);
        }
    }

    @Override
    public void decrementAvailableCopies(Connection cnx, int bookId) {
        changeStock(cnx, bookId, -1);
    }

    @Override
    public void incrementAvailableCopies(Connection cnx, int bookId) {
        changeStock(cnx, bookId, +1);
    }

    private void changeStock(Connection cnx, int bookId, int delta) {
        String sql = "UPDATE book SET available_copies = available_copies + ? WHERE id = ?";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {   // on NE ferme PAS cnx ici
            ps.setInt(1, delta);
            ps.setInt(2, bookId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Mise à jour du stock impossible", e);
        }
    }

    // ---------- Utilitaires ----------

    @FunctionalInterface
    private interface ParamSetter {
        void set(PreparedStatement ps) throws SQLException;
    }

    // Évite de répéter le try-with-resources dans chaque recherche
    private List<Book> queryList(String sql, ParamSetter setter) {
        List<Book> result = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            setter.set(ps);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
            return result;
        } catch (SQLException e) {
            throw new DaoException("Lecture des livres impossible", e);
        }
    }

    // Construit un Book COMPLET (avec Category et Author) à partir d'une ligne du JOIN
    private Book mapRow(ResultSet rs) throws SQLException {
        Book b = new Book();
        b.setId(rs.getInt("id"));
        b.setIsbn(rs.getString("isbn"));
        b.setTitle(rs.getString("title"));
        b.setPublicationYear(rs.getInt("publication_year"));
        b.setPublisher(rs.getString("publisher"));
        b.setPageCount(rs.getInt("page_count"));
        b.setTotalCopies(rs.getInt("total_copies"));
        b.setAvailableCopies(rs.getInt("available_copies"));
        b.setCategory(new Category(rs.getInt("cat_id"), rs.getString("cat_label")));
        b.setAuthor(new Author(rs.getInt("auth_id"), rs.getString("last_name"),
                rs.getString("first_name"), rs.getString("nationality")));
        return b;
    }
}