import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Scanner;


public class LibraryService {

    private Library library;
    private final Connection conn;
    private BookRepository bookRep;
    private UserRepository userRep;

    public LibraryService(Library library) {
        try {
            this.conn = Database.getConnection();
            this.bookRep = new BookRepository(conn);
            this.userRep = new UserRepository(conn);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to connect to database", e);
        }
        this.library = library;
        loadDatabase();
    }

    public void loadDatabase() {
        List<User> users = userRep.loadAllUsers();
        List<Book> books = bookRep.loadBooks();
        for (User user : users) {
            addUser2(user.returnName(), user.returnID());
        }
        for (Book book : books) {
            //addBook(book.getBookName(), book.getAuthor());
            library.returnBooks().add(book);
            if (book.getUserID() != null && book.getUserID() != 0) {
                for (User user : library.users) {
                    if (user.userID.equals(book.getUserID())) {
                        user.borrowBook(book);
                    }
                }
            }
        }
        System.out.println("Loaded " + library.books.size() + " books from database.");
        System.out.println("Loaded " + library.users.size() + " users from database.");
    }

    public void addUser(String name) throws SQLException {

        for (User user : library.returnUsers()) {
            if (user.returnName().equals(name)) {

                System.out.println("User already exists");
                return;
            }
        }
        User newUser = new User(name);

        newUser = userRep.addUserToDatabase(newUser);
        if (newUser == null) {
            System.out.println("Could not add user");
            return;
        }

        library.returnUsers().add(newUser);
    }

    public void addUser2(String name, int ID) {
        for (User user : library.returnUsers()) {
            if (user.returnName().equals(name)) {

                System.out.println("User already exists");
                return;
            }
        }
        library.returnUsers().add(new User(name, ID));
    }

    public void saveBooks(String fileName) {
        try {
            PrintWriter writer = new PrintWriter(fileName + ".txt");
            writer.println("-----------------------------------------------");
            writer.printf("%-28s | %-28s | %s%n", "Title", "Author", "Status");
            writer.println("-----------------------------------------------");
            for (Book book : library.returnBooks()) {
                writer.printf("%-28s| %-28s | %s%n", book.title, book.author, book.status);
            }
            writer.close();
        } catch (FileNotFoundException e) {
            System.out.println("Could not save file!");
        }
    }

    public void loadBook(String fileName) {

        try {
            Scanner fileScanner = new Scanner(new File(fileName + ".txt"));
            if (fileScanner.hasNextLine()) fileScanner.nextLine();
            if (fileScanner.hasNextLine()) fileScanner.nextLine();
            if (fileScanner.hasNextLine()) fileScanner.nextLine();
            while (fileScanner.hasNextLine()) {
                String line = fileScanner.nextLine();
                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] parts = line.split("\\|");

                String titleText = parts[0].trim();
                String authorText = parts[1].trim();
                String statusText = parts[2].trim();


                Book book = new Book(titleText, authorText);

                library.returnBooks().add(book);
                try {
                    Status status = Status.valueOf(statusText);
                    book.status = status;
                } catch (IllegalArgumentException e) {
                    System.out.println("Invalid status in file: " + statusText);
                    continue; // skip this book and keep loading
                }

            }
            fileScanner.close();
            System.out.println("Books loaded successfully!");
        } catch (FileNotFoundException e) {
            System.out.println("Could not save file!");
        }

    }

    public void returnBook(String book, String user) {

        findBook(book).returned();
        findUser(user).removeBook(book);
        bookRep.returnBookInDatabase(book, user);

    }

    public Book addBook(String title, String author) {

        try {
            int id = bookRep.addBookToDatabase(title, author);

            Book b = new Book(id, title, author, Status.AVAILABLE, null);

            library.returnBooks().add(b);

            System.out.println("Book added");

            return b;

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void showBorrowedBooks() {
        System.out.println("-----------------------------------------------");
        System.out.printf("%-28s | %s%n", "Title", "Status");
        System.out.println("-----------------------------------------------");
        for (Book book : library.returnBooks()) {
            if (book.getAvailability() == Status.BORROWED) {

                String status = book.status == Status.AVAILABLE
                        ? "Avalable"
                        : "Borrowed";

                System.out.printf("%-28s | %s%n", book.title, status);
            }
        }
    }

    public void borrowBook(String name, String title) {
        Book book = findBook(title);
        User foundUser = findUser(name);
        if (book == null || foundUser == null) {
            System.out.println("Book or User not found");
            return;
        }

        foundUser.borrowBook(book);
        bookRep.borrowBookInDatabase(name, title);

    }


    public void listBooks() {
        for (int i = 0; i < library.returnBooks().size(); i++) {
            System.out.println(library.returnBooks().get(i).getBookName());
        }
    }

    public Book findBook(String title) {

        for (Book book : library.returnBooks()) {
            if (book.getBookName().equals(title)) {
                return book;
            }
        }
        return null;
    }

    public User findUser(String name) {

        for (User user : library.returnUsers()) {
            if (user.returnName().equals(name)) {
                return user;
            }

        }
        return null;
    }

    public boolean deleteBook(int bookId) throws SQLException {
        Book book = bookRep.findById(bookId);

        if (book == null) {
            return false;
        }

        boolean deleted = bookRep.deleteBookById(bookId);

        if (deleted) {
            library.returnBooks().removeIf(book1 -> Objects.equals(book1.getId(), bookId));
        }

        return deleted;
    }

    public boolean updateBook(Book book) throws SQLException {

        for (Book existingBook : library.returnBooks()) {

            if (Objects.equals(existingBook.getId(), book.getId())) {

                if (!bookRep.updateBook(book)) {
                    return false;
                }

                existingBook.status = book.status;
                existingBook.title = book.title;
                existingBook.author = book.author;
                existingBook.borrowedBook = book.borrowedBook;
                existingBook.userID = book.userID;
                existingBook.borrowedUser = book.borrowedUser;

                return true;
            }
        }

        return false;
    }
}