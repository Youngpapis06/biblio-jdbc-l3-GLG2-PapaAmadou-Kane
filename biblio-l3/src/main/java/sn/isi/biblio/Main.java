package sn.isi.biblio;

import sn.isi.biblio.dao.*;

public class Main {
    public static void main(String[] args) {
        // Catégories avec leur nombre de livres
        CategoryDao categories = new CategoryDaoImpl();
        categories.findAllWithBookCount()
                .forEach((c, n) -> System.out.println(c.getLabel() + " : " + n));

        // Recherche partielle, insensible à la casse
        AuthorDao authors = new AuthorDaoImpl();
        authors.findByLastName("HU").forEach(System.out::println);

        // Recherche par matricule
        StudentDao students = new StudentDaoImpl();
        students.findByStudentNumber("ETU001").ifPresent(System.out::println);

        BookDao books = new BookDaoImpl();
        books.findById(1).ifPresent(b -> System.out.println(
                b + " | " + b.getAuthor().getLastName() + " | " + b.getCategory().getLabel()));
        System.out.println(books.findByTitle("misérables").size() + " livre(s) 'misérables'");
        System.out.println(books.findPage(1, 10).size() + " livres sur la page 1");
    }
}