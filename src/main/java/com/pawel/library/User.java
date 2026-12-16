package com.pawel.library;

import com.fasterxml.jackson.annotation.JsonIgnore;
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
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role = Role.USER;
    @Column(nullable = false, unique = true)
    private String email;
    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;


    protected User() {}

    public User(String name, String email, String passwordHash) {
        this.name = name;
        this.email = email;
        this.passwordHash = passwordHash;
    }
    @JsonIgnore
    public String getPasswordHash() {
        return passwordHash;
    }
    public String getName() {
        return name;
    }

    public Integer getId() {
        return id;
    }

    public Role getRole() {return role;}



    public String getEmail() {return email;}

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

    public boolean hasBorrowedBooks() {
        return !borrowedBooks.isEmpty();
    }

    public void returnBook(Book book) {
        borrowedBooks.remove(book);
        book.returned();
    }
        public void setUserID (Integer id){

            this.id = id;

        }

}