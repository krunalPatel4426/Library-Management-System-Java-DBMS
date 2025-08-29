import java.io.Serializable;

class BST implements Serializable {
    static BST bst = new BST();
    static BST bstUser = new BST();
    static  BST deserializedBSTForBook;
    static  BST deserializedBSTForUser;
    private static final long serialVersionUID = 1L;
    static class Node implements Serializable {
        int data;
        Node left;
        Node right;

        Node(int data) {
            this.data = data;
        }
    }

    Node root = null;

    public Node insert1(int val) {
        root = insert(root, val);
        return root;
    }

    public static Node insert(Node root, int val) {
        if (root == null) {
            root = new Node(val);
            return root;
        }

        if (root.data > val) {
            root.left = insert(root.left, val);
        } else {
            root.right = insert(root.right, val);
        }
        return root;
    }

    public boolean search1(int key) {
        return search(root, key);
    }

    public static boolean search(Node root, int key) {
        if (root == null) {
            return false;
        }
        if (root.data == key) {
            return true;
        }

        if (root.data > key) {
            return search(root.left, key);
        } else {
            return search(root.right, key);
        }
    }

    public void inOrder() {
        inOrder(root);
    }

    public static void inOrder(Node root) {
        if (root == null) {
            return;
        }
        inOrder(root.left);
        System.out.print(root.data + " ");
        inOrder(root.right);
    }

    public Node delete(int val) {
        root = delete(root, val);
        return root;
    }

    public static Node delete(Node root, int val) {
        if (root == null) {
            return root;
        }

        if (root.data < val) {
            root.right = delete(root.right, val);
        } else if (root.data > val) {
            root.left = delete(root.left, val);
        } else {
            if (root.left == null && root.right == null) {
                return null;
            }

            if (root.left == null) {
                return root.right;
            }

            if (root.right == null) {
                return root.left;
            }

            Node IS = InOrderSuccessor(root.right);
            root.data = IS.data;
            root.right = delete(root.right, IS.data);
        }
        return root;
    }

    public static Node InOrderSuccessor(Node root) {
        while (root.left != null) {
            root = root.left;
        }
        return root;
    }
    
    public static void deserializeTree(){
        // System.out.println("bye");
        deserializedBSTForBook = BSTSerializer.deserializeBST("bst.ser");
        // deserializedBSTForBook.inOrder();
        deserializedBSTForUser = BSTSerializer.deserializeBST("bstuser.ser");
        // deserializedBSTForUser.inOrder();
    }

    public static void SerializTree(){
        BSTSerializer.serializeBST(deserializedBSTForBook, "bst.ser");
        BSTSerializer.serializeBST(deserializedBSTForUser, "bstuser.ser");
    }
} 
