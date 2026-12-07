package com.pawel.library;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import jakarta.persistence.Version;
@Entity
@Table(name = "books")
public class Book {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String title;
    private String author;
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "status", columnDefinition = "book_status")
    private Status status;
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User borrowedBy;
    @Version
    private Long version;


    protected Book() {}

    public Book(String title, String author) {

        this.title = title;
        this.author = author;
        this.status = Status.AVAILABLE;

    }

    public Integer getId() {return id;}
    public String getBookName(){return title;}
    public String getAuthor(){return author;}
    public Status getAvailability(){
        return status;
    }
  //  public Integer getUserID(){return userID;}
  public void setBookName(String bookName) {
      this.title = bookName;
  }

    public void setAuthor(String author) {
        this.author = author;
    }

    public void setAvailability(Status availability) {
        this.status = availability;
    }

   public void borrowed(User user){

    borrowedBy =user;
    status = Status.BORROWED;
   }

   public User getBorrowedBy(){
    return borrowedBy;

   }

   public void returned(){
        borrowedBy = null;
        status = Status.AVAILABLE;
    }


}
