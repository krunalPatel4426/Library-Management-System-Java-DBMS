import java.sql.Timestamp;
import javax.swing.JOptionPane;
public class Librarian {
    public void addBook() {
        int bookId;
        String title;
        String author;
        try {
            bookId = Integer.parseInt(JOptionPane.showInputDialog("Enter Book ID: "));
            title = JOptionPane.showInputDialog("Enter Book Title:");
            author = JOptionPane.showInputDialog("Enter Book Author:");

            if(title.equals("") || author.equals("")){
                JOptionPane.showMessageDialog(null, "Invalid Book name or author name.");
                return;
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Invalid Book ID.");
            return;
        }
        DatabaseManager.addBook(bookId, title, author);
    }

    public void removeBook() {
       int bookId;
       try {
        bookId = Integer.parseInt(JOptionPane.showInputDialog("Enter Book ID to Remove:"));
       } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Invalid Book iD.");
            return;
       }
        DatabaseManager.removeBook(bookId);
    }

    public void displayBooks() {
        DatabaseManager.displayBooks();
    }

    public void searchBook(){
        int bookId;
       try {
        bookId = Integer.parseInt(JOptionPane.showInputDialog("Enter Book ID to Search:"));
       } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Invalid Book iD.");
            return;
       }
       DatabaseManager.searchBookInDB(bookId);
    }

    public void addUser() {
        int userId;
        String name;
        String password;
        try {
           userId = Integer.parseInt(JOptionPane.showInputDialog("Enter your UserId: "));
           name = JOptionPane.showInputDialog("Enter Your Name:");
           password = JOptionPane.showInputDialog("Enter Your Password:");
           if(name.equals("") || password.equals("")){
            JOptionPane.showMessageDialog(null, "Invalid User name or Password.");
            return;           }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Invalid User iD.");
            return;
        }
        Timestamp membershipEnd = new Timestamp(System.currentTimeMillis() + 7 * 60 * 1000); // Membership ends in 7 minutes
        if (!BST.deserializedBSTForUser.search1(userId)) {
            if (DatabaseManager.addNewUser(userId, name, password, membershipEnd)) {
                JOptionPane.showMessageDialog(null, "New User Created! ID: " + userId);
            }
        }else{
            JOptionPane.showMessageDialog(null, "User already exists!");
        }
    }

    public void displayUsers() {
        DatabaseManager.displayUsers();
    }

    public void showUserDetails() {
        int userId;
        try {
           userId = Integer.parseInt(JOptionPane.showInputDialog("Enter User ID to View Details:"));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Invalid User iD.");
            return;
        }
        if(BST.deserializedBSTForUser.search1(userId)){
            DatabaseManager.showUserDetails(userId);
        }else{
            JOptionPane.showMessageDialog(null, "User does not exist!");
        }
    }
}
