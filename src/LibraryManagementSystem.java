public class LibraryManagementSystem {
    public static void main(String[] args) {
        BST.deserializeTree();
        LibraryUI ui = new LibraryUI();
        ui.displayMainMenu();
    }
}