package sn.isi.biblio.dao;

import sn.isi.biblio.model.Book;

import java.sql.Connection;
import java.util.List;
import java.util.Optional;

public interface BookDao extends GenericDao<Book, Integer> {
    List<Book> findByTitle(String keyword);
    Optional<Book> findByIsbn(String isbn);
    List<Book> findByAuthorName(String keyword);
    List<Book> findByCategoryLabel(String keyword);
    List<Book> findByAuthorId(int authorId);
    List<Book> findPage(int page, int pageSize);   // bonus : pagination

    // Variantes avec Connection fournie : pour participer à une transaction
    Optional<Book> findByIdForUpdate(Connection cnx, int bookId);
    void decrementAvailableCopies(Connection cnx, int bookId);
    void incrementAvailableCopies(Connection cnx, int bookId);
}