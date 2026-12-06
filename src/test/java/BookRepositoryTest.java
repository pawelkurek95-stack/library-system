
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BookRepositoryTest {

    @Test
    void shouldUpdateBookStatus() throws SQLException {

        Library library = new Library();
        LibraryService service = new LibraryService(library);

        Book book1= service.addBook("example1", "example2");
        //Book book1= service.findBook("example1");

        System.out.println("Book1: " + book1);
        System.out.println("Book1 ID: " + book1.getId());
try {
    Book book2 = new Book(book1.getId(), "example1", "example2", Status.BORROWED, null);
    boolean result = service.updateBook(book2);
    assertTrue(result);

}
        finally{
            boolean result2 = service.deleteBook(book1.getId());
    assertTrue(result2);
        }
    }
}