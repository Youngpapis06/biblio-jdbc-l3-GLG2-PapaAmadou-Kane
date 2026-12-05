package sn.isi.biblio.dao;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Student;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StudentDaoImpl implements StudentDao {

    private static final String COLUMNS =
            "id, student_number, last_name, first_name, email, program, level";

    @Override
    public Student save(Student s) {
        String sql = "INSERT INTO student (student_number, last_name, first_name, email, program, level) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, s.getStudentNumber());
            ps.setString(2, s.getLastName());
            ps.setString(3, s.getFirstName());
            ps.setString(4, s.getEmail());
            ps.setString(5, s.getProgram());
            ps.setString(6, s.getLevel());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    s.setId(keys.getInt(1));
                }
            }
            return s;
        } catch (SQLException e) {
            throw new DaoException("Impossible d'ajouter l'étudiant (matricule ou email déjà utilisé ?)", e);
        }
    }

    @Override
    public Optional<Student> findById(Integer id) {
        String sql = "SELECT " + COLUMNS + " FROM student WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Recherche de l'étudiant impossible", e);
        }
    }

    @Override
    public List<Student> findAll() {
        String sql = "SELECT " + COLUMNS + " FROM student ORDER BY last_name";
        List<Student> result = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
            return result;
        } catch (SQLException e) {
            throw new DaoException("Lecture des étudiants impossible", e);
        }
    }

    @Override
    public boolean update(Student s) {
        String sql = "UPDATE student SET student_number = ?, last_name = ?, first_name = ?, "
                + "email = ?, program = ?, level = ? WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, s.getStudentNumber());
            ps.setString(2, s.getLastName());
            ps.setString(3, s.getFirstName());
            ps.setString(4, s.getEmail());
            ps.setString(5, s.getProgram());
            ps.setString(6, s.getLevel());
            ps.setInt(7, s.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Modification de l'étudiant impossible", e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM student WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Suppression de l'étudiant impossible (il a des emprunts ?)", e);
        }
    }

    @Override
    public Optional<Student> findByStudentNumber(String studentNumber) {
        String sql = "SELECT " + COLUMNS + " FROM student WHERE student_number = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, studentNumber);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Recherche par matricule impossible", e);
        }
    }

    @Override
    public List<Student> findByLastName(String keyword) {
        String sql = "SELECT " + COLUMNS + " FROM student WHERE last_name ILIKE ? ORDER BY last_name";
        List<Student> result = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
            return result;
        } catch (SQLException e) {
            throw new DaoException("Recherche par nom impossible", e);
        }
    }

    private Student mapRow(ResultSet rs) throws SQLException {
        return new Student(rs.getInt("id"), rs.getString("student_number"),
                rs.getString("last_name"), rs.getString("first_name"),
                rs.getString("email"), rs.getString("program"), rs.getString("level"));
    }
}