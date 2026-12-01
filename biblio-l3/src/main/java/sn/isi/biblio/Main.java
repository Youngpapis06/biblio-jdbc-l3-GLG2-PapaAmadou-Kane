package sn.isi.biblio;

import sn.isi.biblio.config.DatabaseConnection;

import java.sql.Connection;
import java.sql.SQLException;

public class Main {
    public static void main(String[] args) {
        try (Connection cnx = DatabaseConnection.getConnection()) {
            System.out.println("Connexion réussie à : " + cnx.getMetaData().getURL());
        } catch (SQLException e) {
            System.out.println("Échec de la connexion : " + e.getMessage());
        }
    }
}