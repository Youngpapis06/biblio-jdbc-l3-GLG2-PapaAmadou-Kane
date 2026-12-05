package sn.isi.biblio.model;

public class Book {

    private int id;
    private String isbn;
    private String title;
    private int publicationYear;
    private String publisher;
    private int pageCount;
    private int totalCopies;
    private int availableCopies;
    private Category category;
    private Author author;

    // Constructeur vide : utilisé par mapRow dans BookDaoImpl
    public Book() {
    }

    // Nouveau livre : entièrement disponible, sans id (généré par la base)
    public Book(String isbn, String title, int publicationYear, String publisher,
                int pageCount, int totalCopies, Category category, Author author) {
        this.isbn = isbn;
        this.title = title;
        this.publicationYear = publicationYear;
        this.publisher = publisher;
        this.pageCount = pageCount;
        this.totalCopies = totalCopies;
        this.availableCopies = totalCopies;
        this.category = category;
        this.author = author;
    }

    // Constructeur complet (ton constructeur actuel, conservé)
    public Book(int id, String isbn, String title, int publicationYear, String publisher,
                int pageCount, int totalCopies, int availableCopies,
                Category category, Author author) {
        this(isbn, title, publicationYear, publisher, pageCount, totalCopies, category, author);
        this.id = id;
        this.availableCopies = availableCopies;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public int getPublicationYear() { return publicationYear; }
    public void setPublicationYear(int publicationYear) { this.publicationYear = publicationYear; }

    public String getPublisher() { return publisher; }
    public void setPublisher(String publisher) { this.publisher = publisher; }

    public int getPageCount() { return pageCount; }
    public void setPageCount(int pageCount) { this.pageCount = pageCount; }

    public int getTotalCopies() { return totalCopies; }
    public void setTotalCopies(int totalCopies) { this.totalCopies = totalCopies; }

    public int getAvailableCopies() { return availableCopies; }
    public void setAvailableCopies(int availableCopies) { this.availableCopies = availableCopies; }

    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }

    public Author getAuthor() { return author; }
    public void setAuthor(Author author) { this.author = author; }

    @Override
    public String toString() {
        return "Book{id=" + id + ", isbn=" + isbn + ", title='" + title + "', "
                + availableCopies + "/" + totalCopies + " dispo}";
    }
}