package sn.isi.biblio.dao;

import sn.isi.biblio.model.Student;
import java.util.List;
import java.util.Optional;
public interface StudentDao extends GenericDao<Student, Integer> {
    Optional<Student> findByStudentNumber(String studentNumber);
    List<Student> findByLastName(String keyword);

}
