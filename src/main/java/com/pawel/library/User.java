package com.pawel.library;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String name;
    @OneToMany(mappedBy = "borrowedBy")
    private List<Book> borrowedBooks = new ArrayList<>();

    protected User() {}

    public User(String name) {
        this.name = name;
    }

    public User(String name, Integer userID) {
        this.name = name;
        this.id = userID;
    }

    public String getName() {
        return name;
    }

    public Integer getId() {
        return id;
    }

    public void changeName(String newName) {
        if (newName == null || newName.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }

        this.name = newName;
    }
    public void borrowBook(Book book) {
        if (book.getAvailability() == Status.BORROWED) {
            System.out.println("Already borrowed");
            return;
        }
        borrowedBooks.add(book);
        book.borrowed(this);

    }

    public void removeBook(String book2) {
        for (int i = 0; i < borrowedBooks.size(); i++) {
            if (borrowedBooks.get(i).getBookName().equals(book2)) {
                borrowedBooks.get(i).returned();
                borrowedBooks.remove(i);
                return;
            }
        }
    }

    public void returnBook(Book book) {
        borrowedBooks.remove(book);
        book.returned();
    }
        public void setUserID (Integer id){

            this.id = id;

        }

}