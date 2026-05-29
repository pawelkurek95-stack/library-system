public class Book {

    String title;
    String author;
    User borrowedBook;
    Status status;
    Integer userID;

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
    public String getBookName(){

        return title;
    }
    public Status getAvailability(){
        return status;
    }

   public void borrowed(User user){

    borrowedBook =user;
    status = Status.BORROWED;
   }
   public void returned(){
        borrowedBook = null;
        status = Status.AVAILABLE;
    }


}
