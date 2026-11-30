import java.sql.*;
import java.util.ArrayList;
import java.util.List;

    public class BookRepository {
    private final Connection conn;
    public BookRepository(Connection conn) {
        this.conn = conn;
    }

    public List<Book> loadBooks() {
        String sql = "SELECT id, title, author, status, user_id FROM books";
        List<Book> list = new ArrayList<>();
        try (

                Statement stmt1 = conn.createStatement();
                ResultSet rsBooks = stmt1.executeQuery(sql)) {

            while (rsBooks.next()) {
                int rawUserId = rsBooks.getInt("user_id");
                Integer userId = rsBooks.wasNull() ? null : rawUserId;
                Book book = new Book(rsBooks.getString("title"), rsBooks.getString("author"), userId);
                book.status = Status.valueOf(rsBooks.getString("status"));
                list.add(book);

            }
        }

        catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }



/*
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


 */

    public int addBookToDatabase(String title, String author) throws SQLException {
        String sql = "INSERT INTO books(title, author) VALUES (?, ?) ";
        PreparedStatement stmt = conn.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS);
        stmt.setString(1, title);
        stmt.setString(2, author);
        stmt.executeUpdate();
        ResultSet keys = stmt.getGeneratedKeys();

        if (keys.next()) {
            int id = keys.getInt(1);
            return id;
        }
        throw new SQLException("Failed to retrieve generated ID");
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

    public Book findById(int bookID) throws SQLException {
        String findByIdSql = "SELECT id, title, author, status, user_id FROM books WHERE id = ?";
        PreparedStatement findUserStmt = conn.prepareStatement(findByIdSql);
        findUserStmt.setInt(1, bookID);
        ResultSet userRs = findUserStmt.executeQuery();
        if (!userRs.next()) {
            System.out.println("Book not found");
            return null ;
        }
            Integer id = userRs.getInt("id");
            String title = userRs.getString("title");
            String author = userRs.getString("author");
            String status = userRs.getString("status");
            int rawUserId = userRs.getInt("user_id");
            Integer userId = userRs.wasNull() ? null : rawUserId;
            Status status1 = null;
        if (status != null) {
           status1 = Status.valueOf(status);
        }


        return new Book(id,title,author,status1,userId);
        }

        public List<Book> findBookByTitle(String title) throws SQLException {
        String findBookSql = "SELECT id, title, author, status, user_id FROM books WHERE title = ?";
        PreparedStatement findBookStmt = conn.prepareStatement(findBookSql);
        findBookStmt.setString(1, title);
        ResultSet bookRs = findBookStmt.executeQuery();
        List<Book> returnBooks = new ArrayList<>();
       // if (!bookRs.next()) {
        //    System.out.println("Book not found");
        //    return null ;
       // }

            while(bookRs.next()) {
                Integer id = bookRs.getInt("id");
                String author = bookRs.getString("author");
                String status = bookRs.getString("status");
                int rawUserId = bookRs.getInt("user_id");
                Integer userId = bookRs.wasNull() ? null : rawUserId;
                Status status1 = null;
                if (status != null) {
                    status1 = Status.valueOf(status);
                }
                returnBooks.add(new Book(id,title,author,status1,userId));
            }

            return returnBooks;
        }

        public boolean deleteBookById(int bookID) throws SQLException {
        String deleteBookSql = "DELETE FROM books WHERE id = ?";
        PreparedStatement deleteBookStmt = conn.prepareStatement(deleteBookSql);
        deleteBookStmt.setInt(1, bookID);
        int rowsDeleted = deleteBookStmt.executeUpdate();
        if (rowsDeleted == 1) {
            System.out.println("Book deleted in database");
        }
        return rowsDeleted > 0;
        }

        public boolean updateBook(Book book) throws SQLException {
        String sql = "UPDATE books SET title = ?, author = ?, status = ?::book_status, user_id = ? WHERE id = ?";
        PreparedStatement updateBookStmt = conn.prepareStatement(sql);
        updateBookStmt.setString(1, book.title);
        updateBookStmt.setString(2, book.author);
        updateBookStmt.setString(3,book.getAvailability().name());
            if (book.getUserID() == null) {
                updateBookStmt.setNull(4, Types.INTEGER);
            } else {
                updateBookStmt.setInt(4, book.getUserID());
            }
        updateBookStmt.setInt(5,book.getId());
        if(updateBookStmt.executeUpdate() == 1) {return true;}
        return false;



        }
}

