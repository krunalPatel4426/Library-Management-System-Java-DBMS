
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

public class BSTSerializer {

    public static void serializeBST(BST bst, String filename) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            System.out.println("Serializing BST to file: " + filename);
            oos.writeObject(bst);
            System.out.println("BST serialized successfully");
        } catch (IOException e) {
            System.out.println("Error serializing BST: " + e.getMessage());
        }
    }

    public static BST deserializeBST(String filename) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
            System.out.println("Deserializing BST from file: " + filename);
            BST bst = (BST) ois.readObject();
            System.out.println("BST deserialized successfully");
            return bst;
        } catch (IOException e) {
            System.out.println("Error deserializing BST: " + e.getMessage());
            return null;
        } catch (ClassNotFoundException e) {
            System.out.println("Error deserializing BST: " + e.getMessage());
            return null;
        }
    }

}
