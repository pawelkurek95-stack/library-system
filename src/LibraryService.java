import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.Scanner;


public class LibraryService {

   private Library library;

   public LibraryService(Library library){
       this.library = library;

   }

    public void addUser(String name)
    {
        for(User user : library.returnUsers()) {
            if (user.returnName().equals(name)) {

                System.out.println("User already exists");
                return;
            }
        }
        library.returnUsers().add( new User(name));
    }

    public void saveBooks(String fileName){
        try {
            PrintWriter writer = new PrintWriter(fileName +".txt");
            writer.println("-----------------------------------------------");
            writer.printf( "%-28s | %-28s | %s%n", "Title", "Author", "Status");
            writer.println( "-----------------------------------------------");
            for(Book book: library.returnBooks()){
                writer.printf("%-28s| %-28s | %s%n" ,book.title, book.author,book.status);
            }
            writer.close();
        }
        catch (FileNotFoundException e) {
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
        }

        catch(FileNotFoundException e){
            System.out.println("Could not save file!");
        }

    }

    public void returnBook(String book, String user){

        findBook(book).returned();
        findUser(user).removeBook(book);

    }

    public void addBook(String title, String author){
        Book b = new Book(title, author);
        library.returnBooks().add(b);
        System.out.println("Book added");
    }

    public void showBorrowedBooks(){
        System.out.println("-----------------------------------------------");
        System.out.printf("%-28s | %s%n", "Title", "Status");
        System.out.println("-----------------------------------------------");
        for(Book book: library.returnBooks()){
            if(book.getAvailability()== Status.BORROWED){

                System.out.println(book.getBookName());
                String status = book.status == Status.AVAILABLE
                        ?"Avalable"
                        :"Borrowed";

                System.out.printf("%-28s | %s%n", book.title, status);
            }
        }
    }

    public void listBooks(){
        for(int i = 0; i < library.returnBooks().size(); i++  )
        {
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


}
