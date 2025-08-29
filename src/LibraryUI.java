
import java.sql.Timestamp;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class LibraryUI {

    private JFrame frame;
    private Librarian librarian;

    public LibraryUI() {
        this.librarian = new Librarian();
        frame = new JFrame("Library Management System");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(400, 300);
    }

    public void displayMainMenu() {
        String[] options = {"Enter as Librarian", "Enter as User"};
        int choice = JOptionPane.showOptionDialog(frame, "Welcome to Library Management System", "Library Management System",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);

        switch (choice) {
            case 0:
                librarianLogin();
                break;
            case 1:
                userLogin();
                break;
            default:
                BST.bst.inOrder();
                BST.SerializTree();
                System.exit(0);
        }
    }

    private void librarianLogin() {
        String password = JOptionPane.showInputDialog("Enter Librarian Password:");
        if ("Lab".equals(password)) {
            displayLibrarianMenu();
        } else {
            JOptionPane.showMessageDialog(frame, "Incorrect Password!");
            displayMainMenu();
        }
    }

    private void displayLibrarianMenu() {
        String[] options = {"Add Book", "Remove Book", "Display Books", "Search Book", "Add User", "Show All Users", "Show User Details", "Back"};
        int choice = JOptionPane.showOptionDialog(frame, "Librarian Menu", "Library Management System",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);

        switch (choice) {
            case 0:
                librarian.addBook();
                break;
            case 1:
                librarian.removeBook();
                break;
            case 2:
                librarian.displayBooks();
                break;
            case 3:
                librarian.searchBook();
                break;
            case 4:
                librarian.addUser();
                break;
            case 5:
                librarian.displayUsers();
                break;
            case 6:
                librarian.showUserDetails();
                break;
            case 7:
                displayMainMenu();
                return;
        }
        displayLibrarianMenu();
    }

    private void userLogin() {
        String[] options = {"New User", "Existing User", "Back"};
        int choice = JOptionPane.showOptionDialog(frame, "User Login", "Library Management System",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);

        switch (choice) {
            case 0:
                createNewUser();
                break;
            case 1:
                authenticateUser();
                break;
            case 2:
                displayMainMenu();
                return;
        }
        userLogin();
    }

    private void createNewUser() {
        String name;
        int userId;
        String password;
        try {
           userId = Integer.parseInt(JOptionPane.showInputDialog("Enter your UserId: "));
           name = JOptionPane.showInputDialog("Enter Your Name:");
           password = JOptionPane.showInputDialog("Enter Your Password:");
           if(name.equals("") || password.equals("")){
               JOptionPane.showMessageDialog(frame, "Invalid Name or Password");
               return;
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Invalid User iD.");
            return;
        }
        Timestamp membershipEnd = new Timestamp(System.currentTimeMillis() + 7 * 60 * 1000); // Membership ends in 7 minutes
        if (!BST.deserializedBSTForUser.search1(userId)) {
            if (DatabaseManager.addNewUser(userId, name, password, membershipEnd)) {
                JOptionPane.showMessageDialog(frame, "New User Created! ID: " + userId);
            }
        } else {
            JOptionPane.showMessageDialog(frame, "User already exists!");
        }
    }

    private void authenticateUser() {
        int userId;
        try {
            userId = Integer.parseInt(JOptionPane.showInputDialog("Enter User ID:"));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Invalid User iD.");
            return;
        }
        String password = JOptionPane.showInputDialog("Enter Password:");

        if (DatabaseManager.validateUser(userId, password)) {
            if (DatabaseManager.isMembershipExpired(userId)) {
                // JOptionPane.showMessageDialog(frame, "Membership Expired!");
                // DatabaseManager.removeUser(userId);
                String[] options = {"Renew Membership", "Delete User ID", "Back"};
                int choice = JOptionPane.showOptionDialog(frame, "Membership Expired!", "Library Management System",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);
                switch(choice){
                    case 0 : 
                    Timestamp membershipEnd = new Timestamp(System.currentTimeMillis() + 7 * 60 * 1000); 
                    DatabaseManager.renewMembership(userId, membershipEnd);
                    return;
                    case 1 :
                    DatabaseManager.removeUser(userId); 
                    return;
                    case 2 :
                    return;
                }
            } else {
                displayUserMenu(userId);
            }
        } else {
            JOptionPane.showMessageDialog(frame, "Invalid Credentials!");
        }
    }

    private void displayUserMenu(int userId) {
        String[] options = {"Borrow Book", "Return Book", "Show Book Details", "Search Book", "Back"};
        int choice = JOptionPane.showOptionDialog(frame, "User Menu", "Library Management System",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);

        switch (choice) {
            case 0:
                borrowBook(userId);
                break;
            case 1:
                returnBook(userId);
                break;
            case 2:
                displayBooksForUser();
                break;
            case 3:
                searchBookForUser();
                break;
            case 4:
                displayMainMenu();
                return;
        }
        displayUserMenu(userId);
    }

    private void borrowBook(int userId) {
        int bookId;
        try {
            bookId = Integer.parseInt(JOptionPane.showInputDialog("Enter Book ID to Borrow:"));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Invalid Book iD.");
            return;
        }
        DatabaseManager.borrowBook(userId, bookId);
    }

    private void searchBookForUser() {
        int bookId;
        try {
            bookId = Integer.parseInt(JOptionPane.showInputDialog("Enter Book ID You want to search:"));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Invalid Book iD.");
            return;
        }
        DatabaseManager.searchBookInDB(bookId);
    }

    private void returnBook(int userId) {
        int bookId;
        try {
            bookId = Integer.parseInt(JOptionPane.showInputDialog("Enter Book ID to Return:"));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Invalid Book iD.");
            return;
        }
        DatabaseManager.returnBook(userId, bookId);
    }

    private void displayBooksForUser() {
        DatabaseManager.displayBooks();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LibraryUI ui = new LibraryUI();
            ui.displayMainMenu();
        });
    }
}
