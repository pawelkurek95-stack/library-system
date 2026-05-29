import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.sql.*;
import java.util.Scanner;


public class LibraryService {

    private Library library;
    private final Connection conn;

    public LibraryService(Library library) {
        try {
            this.conn = Database.getConnection();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to connect to database", e);
        }
        this.library = library;
        loadDatabase();
    }


    public void loadDatabase() {
        String sql = "SELECT id, title, author, status, user_id FROM books";
        String sql2 = "SELECT id, name FROM users";
        try (
                Statement stmt1 = conn.createStatement();
                Statement stmt2 = conn.createStatement();
                ResultSet rsBooks = stmt1.executeQuery(sql);
                ResultSet rsUsers = stmt2.executeQuery(sql2)) {

            while (rsUsers.next()) {
                addUser2(rsUsers.getString("name"), rsUsers.getInt("id"));
            }

            while (rsBooks.next()) {
                int rawUserId = rsBooks.getInt("user_id");
                Integer userId = rsBooks.wasNull() ? null : rawUserId;

                // addBook(rsBooks.getString("title"), rsBooks.getString("author"));
                Book book = new Book(rsBooks.getString("title"), rsBooks.getString("author"), userId);
                book.status = Status.valueOf(rsBooks.getString("status"));
                library.returnBooks().add(book);
                if (rawUserId != 0) {
                    for (User user : library.users) {
                        if (user.userID == rawUserId) {
                            user.borrowBook(book);
                        }
                    }

                }
            }
            System.out.println("Loaded " + library.books.size() + " books from database.");
            System.out.println("Loaded " + library.users.size() + " users from database.");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    public void addUser(String name) {
        for (User user : library.returnUsers()) {
            if (user.returnName().equals(name)) {

                System.out.println("User already exists");
                return;
            }
        }
        library.returnUsers().add(new User(name));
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

    }

    public void addBook(String title, String author) {
        Book b = new Book(title, author);
        library.returnBooks().add(b);
        try {
            addBookToDatabase(title, author);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        System.out.println("Book added");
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

    public void addBookToDatabase(String title, String author) throws SQLException {
        String sql = "INSERT INTO books(title, author) VALUES (?, ?) ";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, title);
        stmt.setString(2, author);
        stmt.executeUpdate();

    }

    public void addUserToDatabase(String name) throws SQLException {
        String sql = "INSERT INTO user(name) VALUES (?)";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, name);
        stmt.executeUpdate();

    }

    public void borrowBookInDatabase(String name, String title)  {
        String findUserSql = "SELECT id FROM users WHERE name = ?";
        String findBookSql = "SELECT id, status FROM books WHERE title = ?";
        String updateBookSql = "UPDATE books SET status = ?, user_id = ? WHERE id = ?";

        try (
                PreparedStatement findUserStmt = conn.prepareStatement(findUserSql);
                PreparedStatement findBookStmt = conn.prepareStatement(findBookSql);
                PreparedStatement updateBookStmt = conn.prepareStatement(updateBookSql)
        ) {
            findUserStmt.setString(1, name);
            ResultSet userRs = findUserStmt.executeQuery();

            if (!userRs.next()) {
                System.out.println("User not found");
                return;
            }

            int userId = userRs.getInt("id");

            findBookStmt.setString(1, title);
            ResultSet bookRs = findBookStmt.executeQuery();

            if (!bookRs.next()) {
                System.out.println("Book not found");
                return;
            }

            int bookId = bookRs.getInt("id");
            String status = bookRs.getString("status");

            if ("BORROWED".equals(status)) {
                System.out.println("Book already borrowed");
                return;
            }

            updateBookStmt.setString(1, Status.BORROWED.name());
            updateBookStmt.setInt(2, userId);
            updateBookStmt.setInt(3, bookId);

            int rowsUpdated = updateBookStmt.executeUpdate();

            if (rowsUpdated == 1) {
                System.out.println("Book borrowed in database");
            } else {
                System.out.println("Borrow failed");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void returnBookInDatabase(String bookTitle, String userName) {
        String sql = """
            
                UPDATE books
                            SET user_id = NULL, status = ?
                            WHERE title = ?
            AND user_id = (SELECT id FROM users WHERE
                name = ?)
            """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, Status.AVAILABLE.name());
            ps.setString(2, bookTitle);
            ps.setString(3, userName);

            int rowsUpdated = ps.executeUpdate();

            if (rowsUpdated == 1) {
                System.out.println("Book returned in database");
            } else {
                System.out.println("Book not found or not borrowed by this user");
            }

        } catch (SQLException e) {
            e.printStackTrace();

    }

}
}
