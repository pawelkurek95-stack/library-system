import java.util.ArrayList;


public class Library {

    ArrayList<Book> books = new ArrayList<>();
    ArrayList<User> users = new ArrayList<>();

    public ArrayList<Book> returnBooks()
    {
        return books;

    }
    public ArrayList<User> returnUsers()
    {
        return users;

    }
}
