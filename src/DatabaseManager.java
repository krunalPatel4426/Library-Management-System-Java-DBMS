
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import javax.swing.JOptionPane;

public class DatabaseManager {

    private static final String URL = "jdbc:mysql://localhost:3306/library_db";
    private static final String USER = "root";
    private static final String PASSWORD = "";
    // public static BST bst = new BST();

    private static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static int addBook(int bookId, String title, String author) {
        if (!BST.deserializedBSTForBook.search1(bookId)) {
            String query = "{CALL insertBook(?, ?, ?)}";
            try (Connection conn = getConnection(); CallableStatement pstmt = conn.prepareCall(query)) {
                pstmt.setInt(1, bookId);
                pstmt.setString(2, title);
                pstmt.setString(3, author);
                pstmt.executeUpdate();
                JOptionPane.showMessageDialog(null, "Book Added Successfully! ID = " + bookId);

                //adding bookId into the tree
                BST.deserializedBSTForBook.insert1(bookId);
            } catch (SQLException e) {
                e.printStackTrace();
            }
            return bookId;
        } else {
            JOptionPane.showMessageDialog(null, bookId + " This Book ID is already in use. plz try again.");
            return 0;
        }
    }

    public static void removeBook(int bookId) {
        if (BST.deserializedBSTForBook.search1(bookId)) {
            try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement("DELETE FROM books WHERE id = ?")) {
                pstmt.setInt(1, bookId);
                pstmt.executeUpdate();
                BST.deserializedBSTForBook.delete(bookId);
                JOptionPane.showMessageDialog(null, "Book Removed Successfully!");
            } catch (SQLException e) {
                e.printStackTrace();
            }
        } else {
            JOptionPane.showMessageDialog(null, "Invalid Book ID!");
        }
    }

    public static void displayBooks() {
        String query = "SELECT id, title, author, status FROM books";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(query); ResultSet rs = pstmt.executeQuery()) {
            StringBuilder sb = new StringBuilder("Available Books:\n");
            while (rs.next()) {
                int id = rs.getInt("id");
                String title = rs.getString("title");
                String author = rs.getString("author");
                String status = rs.getString("status");
                sb.append("ID: ").append(id).append(", Title: ").append(title).append(", Author: ").append(author).append(", Status: ").append(status).append("\n");
            }
            JOptionPane.showMessageDialog(null, sb.toString());
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void searchBookInDB(int bookId) {
        if (BST.deserializedBSTForBook.search1(bookId)) {
            try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement("SELECT * FROM books WHERE id = ?")) {
                pstmt.setInt(1, bookId);
                ResultSet rs = pstmt.executeQuery();
                while (rs.next()) {
                    int id = rs.getInt(1);
                    String title = rs.getString(2);
                    String author = rs.getString(3);
                    String status = rs.getString(4);
                    JOptionPane.showMessageDialog(null, "ID: " + id + ", Title: " + title + ", Author: " + author + ", Status:" + status);
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        } else {
            JOptionPane.showMessageDialog(null, "Invalid Book ID!");
        }
    }

    public static boolean addNewUser(int userId, String name, String password, Timestamp membershipEnd) {
        String query = "{CALL insertUser(?, ?, ?, ?)}";
        try (Connection conn = getConnection(); CallableStatement pstmt = conn.prepareCall(query)) {
            pstmt.setInt(1, userId);
            pstmt.setString(2, name);
            pstmt.setString(3, password);
            pstmt.setTimestamp(4, membershipEnd);
            pstmt.executeUpdate();
            BST.deserializedBSTForUser.insert1(userId);
            JOptionPane.showMessageDialog(null, "User Added Successfully! ID = " + userId);

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
        return true;
    }

    public static boolean isBookExists(int bookId) {
        return BST.deserializedBSTForBook.search1(bookId);
    }

    public static boolean isUserExists(int userId) {
        return BST.deserializedBSTForUser.search1(userId);
    }

    public static boolean isMembershipExpired(int userId) {
        if (BST.deserializedBSTForUser.search1(userId)) {
            try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement("SELECT membership_end FROM users WHERE id = ?")) {
                pstmt.setInt(1, userId);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) { // Check if the ResultSet has a next row
                    Timestamp membershipEnd = rs.getTimestamp("membership_end");
                    return new Timestamp(System.currentTimeMillis()).after(membershipEnd);
                } else {
                    JOptionPane.showMessageDialog(null, "Invalid User ID!");
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        } else {
            JOptionPane.showMessageDialog(null, "Invalid User ID!");
        }
        return false;
    }

    public static void removeUser(int userId) {
        Connection conn = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false);

            // Delete transactions for the user
            String deleteTransactionsQuery = "DELETE FROM transactions WHERE user_id =?";
            try (PreparedStatement deleteTransactionsStmt = conn.prepareStatement(deleteTransactionsQuery)) {
                deleteTransactionsStmt.setInt(1, userId);
                deleteTransactionsStmt.executeUpdate();
            }

            // Get the list of borrowed books for the user
            String getBooksQuery = "SELECT id FROM books WHERE borrowed_by = ?";
            try (PreparedStatement getBooksStmt = conn.prepareStatement(getBooksQuery)) {
                getBooksStmt.setInt(1, userId);
                ResultSet rs = getBooksStmt.executeQuery();
                while (rs.next()) {
                    int bookId = rs.getInt("id");
                    // Update book status to Available and set borrowed_by to NULL
                    String updateBookQuery = "UPDATE books SET status = 'Available', borrowed_by = NULL WHERE id = ?";
                    try (PreparedStatement updateBookStmt = conn.prepareStatement(updateBookQuery)) {
                        updateBookStmt.setInt(1, bookId);
                        updateBookStmt.executeUpdate();

                        // Insert a record into the transactions table for the return
                        // String addTransactionQuery = "INSERT INTO transactions (user_id, book_id, action, timestamp) VALUES (?, ?, 'Return', ?)";
                        // try (PreparedStatement addTransactionStmt = conn.prepareStatement(addTransactionQuery)) {
                        //     addTransactionStmt.setInt(1, userId);
                        //     addTransactionStmt.setInt(2, bookId);
                        //     addTransactionStmt.setTimestamp(3, new Timestamp(System.currentTimeMillis()));
                        //     addTransactionStmt.executeUpdate();
                        // }
                    }
                }
            }

            // Delete the user
            String deleteUserQuery = "DELETE FROM users WHERE id = ?";
            try (PreparedStatement deleteUserStmt = conn.prepareStatement(deleteUserQuery)) {
                deleteUserStmt.setInt(1, userId);
                deleteUserStmt.executeUpdate();
            }

            conn.commit();
            JOptionPane.showMessageDialog(null, "User and borrowed books removed successfully!");
            BST.deserializedBSTForUser.delete(userId);
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    rollbackEx.printStackTrace();
                }
            }
            e.printStackTrace();
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public static void borrowBook(int userId, int bookId) {
        if (!isUserExists(userId)) {
            JOptionPane.showMessageDialog(null, "Invalid User ID!");
            return;
        }

        if (!isBookExists(bookId)) {
            JOptionPane.showMessageDialog(null, "Invalid Book ID!");
            return;
        }

        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement("UPDATE books SET status = 'Borrowed', borrowed_by = ? WHERE id = ? AND status = 'Available'")) {
            pstmt.setInt(1, userId);
            pstmt.setInt(2, bookId);
            int rowsUpdated = pstmt.executeUpdate();
            if (rowsUpdated > 0) {
                // Add a record to the transactions table for the borrow
                String addTransactionQuery = "INSERT INTO transactions (user_id, book_id, action, timestamp) VALUES (?, ?, 'Borrow', ?)";
                try (PreparedStatement addTransactionStmt = conn.prepareStatement(addTransactionQuery)) {
                    addTransactionStmt.setInt(1, userId);
                    addTransactionStmt.setInt(2, bookId);
                    addTransactionStmt.setTimestamp(3, new Timestamp(System.currentTimeMillis()));
                    addTransactionStmt.executeUpdate();
                }
                JOptionPane.showMessageDialog(null, "Book Borrowed Successfully!");
            } else {
                JOptionPane.showMessageDialog(null, "Book is not available or already borrowed!");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void returnBook(int userId, int bookId) {
        if (!isUserExists(userId)) {
            JOptionPane.showMessageDialog(null, "Invalid User ID!");
            return;
        }

        if (!isBookExists(bookId)) {
            JOptionPane.showMessageDialog(null, "Invalid Book ID!");
            return;
        }

        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement("UPDATE books SET status = 'Available', borrowed_by = NULL WHERE id = ? AND borrowed_by = ?")) {
            pstmt.setInt(1, bookId);
            pstmt.setInt(2, userId);
            int rowsUpdated = pstmt.executeUpdate();
            if (rowsUpdated > 0) {
                // Add a record to the transactions table for the return
                String addTransactionQuery = "INSERT INTO transactions (user_id, book_id, action, timestamp) VALUES (?, ?, 'Return', ?)";
                try (PreparedStatement addTransactionStmt = conn.prepareStatement(addTransactionQuery)) {
                    addTransactionStmt.setInt(1, userId);
                    addTransactionStmt.setInt(2, bookId);
                    addTransactionStmt.setTimestamp(3, new Timestamp(System.currentTimeMillis()));
                    addTransactionStmt.executeUpdate();
                }
                JOptionPane.showMessageDialog(null, "Book Returned Successfully!");
            } else {
                JOptionPane.showMessageDialog(null, "You have not borrowed this book or the book is already available!");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static boolean validateUser(int userId, String password) {
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement("SELECT * FROM users WHERE id = ? AND password = ?")) {
            pstmt.setInt(1, userId);
            pstmt.setString(2, password);
            ResultSet rs = pstmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static void displayUsers() {
        String query = "SELECT id, name, password FROM users";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(query); ResultSet rs = pstmt.executeQuery()) {
            StringBuilder sb = new StringBuilder("Users:\n");
            while (rs.next()) {
                int userId = rs.getInt("id");
                String name = rs.getString("name");
                sb.append("ID: ").append(userId).append(", Name: ").append(name).append("\n");
                JOptionPane.showMessageDialog(null, sb.toString());
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void showUserDetails(int userId) {
        String query = "SELECT name, password FROM users WHERE id = ?";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                String name = rs.getString("name");
                String password = rs.getString("password");
                StringBuilder sb = new StringBuilder("User Details:\nID: " + userId + "\nName: " + name + "\nPassword: " + password + "\n");

            // Get the books borrowed by the user
            String borrowedBooksQuery = "SELECT b.id, b.title, b.author FROM books b WHERE b.borrowed_by = ?";
            try (PreparedStatement borrowedBooksStmt = conn.prepareStatement(borrowedBooksQuery)) {
                borrowedBooksStmt.setInt(1, userId);
                ResultSet borrowedBooksRs = borrowedBooksStmt.executeQuery();
                sb.append("Borrowed Books:\n");
                while (borrowedBooksRs.next()) {
                    int bookId = borrowedBooksRs.getInt("id");
                    String title = borrowedBooksRs.getString("title");
                    String author = borrowedBooksRs.getString("author");
                    sb.append("ID: ").append(bookId).append(", Title: ").append(title).append(", Author: ").append(author).append("\n");
                }
            }
            JOptionPane.showMessageDialog(null, sb.toString());
            } else {
                JOptionPane.showMessageDialog(null, "Invalid User ID!");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void renewMembership(int userId, Timestamp membershipEnd) {
        String query = "UPDATE users SET membership_end = ? WHERE id = ?";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setTimestamp(1, membershipEnd);
            pstmt.setInt(2, userId);
            pstmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
