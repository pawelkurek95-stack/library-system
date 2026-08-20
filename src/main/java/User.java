import java.util.ArrayList;

public class User {
    String name;
    Integer userID;
    ArrayList<Book> borrowedBooks = new ArrayList<>();

    public User(String name) {
        this.name = name;
    }

    public User(String name, Integer userID) {
        this.name = name;
        this.userID = userID;
    }

    public String returnName() {
        return name;
    }

    public Integer returnID() {
        return userID;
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
                borrowedBooks.remove(i);
            }
        }
    }
        public void setUserID (Integer id){

            this.userID = id;

        }

}