package sn.isi.biblio.dao;

import sn.isi.biblio.model.Category;
import java.util.Map;


public interface CategoryDao extends GenericDao<Category, Integer>{
    int countBooks(int categoryId);
    Map<Category, Integer> findAllWithBookCount();

}
