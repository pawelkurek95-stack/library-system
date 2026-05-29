import java.sql.SQLException;
import java.util.Scanner;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {

    private static Scanner scanner = new Scanner(System.in);
    private static LibraryService libraryService;

    public static void main(String[] args) {

        Library library = new Library();
        libraryService =new LibraryService(library);
      //   library.addBook("Dune", "ww");
      //  library.addBook("The Hobbit", "ww");
        while(true) {
            showMenu();
            if (scanner.hasNextInt()) {
                int input = scanner.nextInt();
                scanner.nextLine();
               // int input = Integer.parseInt(scanner.nextLine());
                if (input >= 1 && input <= 8) {
                    switch (input) {
                        case 1:
                           handleAddBook(library);
                            break;
                        case 2:
                            System.out.println("List of books");
                            libraryService.listBooks();
                            break;
                        case 3:
                            handleBorrowedBooks(library);
                            break;
                        case 4:
                         handleReturnedBooks(library);
                            break;
                        case 5:
                            System.out.println("Show borrowed books");
                            libraryService.showBorrowedBooks();
                            break;
                        case 6:
                            System.out.println("Give file name:");
                            String fileName = scanner.nextLine();
                            libraryService.saveBooks(fileName);
                            break;
                        case 7:
                        System.out.println("Give file name:");
                        String fileName2 = scanner.nextLine();
                        libraryService.loadBook(fileName2);
                        break;
                        case 8:
                            return;
                        default:
                            System.out.println("Error");
                            break;
                    }
                } else {
                    System.out.println("WRONG OPTION/NUMBER");
                    scanner.next();
                }
            } else {
                System.out.println("Thats not a number try again");
                scanner.next();
            }
        }
    }
    private static void showMenu(){
        System.out.println("1 Add book");
        System.out.println("2 List books");
        System.out.println("3 Borrow books");
        System.out.println("4 Return books");
        System.out.println("5 Show borrowed books");
        System.out.println("6 Save books");
        System.out.println("7 Load books");
        System.out.println("8 Exit");
        System.out.println("Enter number:");
    }
    private static void handleAddBook(Library library) {
        System.out.println("Title of the book:");
        String title = scanner.nextLine();
        System.out.println("Author of the book:" + title);
        String author= scanner.nextLine();
        System.out.println("Second value "+ author);
        libraryService.addBook(title, author);

    }
    private static void handleBorrowedBooks(Library library){
        System.out.println("Name of user:");
        String name= scanner.nextLine();
        libraryService.addUser(name);
        System.out.println("Title of the book:");
        String bookName = scanner.nextLine();
        Book book = libraryService.findBook(bookName);
        User foundUser = libraryService.findUser(name);
        if (book == null|| foundUser == null) {
            System.out.println("Book or User not found");
            return;
        }
        libraryService.findUser(name).borrowBook(book);
        libraryService.borrowBookInDatabase(name,bookName);
    }
    private static void handleReturnedBooks(Library library){
        System.out.println("Name of user:");
        String userName= scanner.nextLine();
        System.out.println("Title of the book:");
        String bookTitle = scanner.nextLine();
        libraryService.returnBook(bookTitle,userName);
        System.out.println("Book returned");
        libraryService.returnBookInDatabase(bookTitle,userName);
    }
}