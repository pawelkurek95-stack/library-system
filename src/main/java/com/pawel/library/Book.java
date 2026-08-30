package com.pawel.library;

import jakarta.persistence.*;

@Entity
@Table(name = "books")
public class Book {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer id;
    String title;
    String author;
    @ManyToOne
    @JoinColumn(name = "user_id")
    Status status;
    Integer userID;
    User borrowedUser;

    public Book(String title, String author) {

        this.title = title;
        this.author = author;
        this.status = Status.AVAILABLE;

    }
    public Book(String title, String author, Integer userID) {

        this.title = title;
        this.author = author;
        this.status = Status.AVAILABLE;
        this.userID= userID;

    }
    public Book(Integer id, String title, String author, Status status, Integer userID) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.status = status;
        this.userID= userID;

    }
    public Integer getId() {return id;}
    public String getBookName(){return title;}
    public String getAuthor(){return author;}
    public Status getAvailability(){
        return status;
    }
    public Integer getUserID(){return userID;}

   public void borrowed(User user){

    borrowedBook =user;
    status = Status.BORROWED;
   }
   public void returned(){
        borrowedBook = null;
        status = Status.AVAILABLE;
    }


}
