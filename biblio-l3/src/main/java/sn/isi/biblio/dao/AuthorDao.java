package sn.isi.biblio.dao;

import sn.isi.biblio.model.Author;

import java.util.List;

public interface AuthorDao extends GenericDao<Author, Integer> {
    List<Author> findByLastName(String keyword);
    int countBooks(int authorId);
}
