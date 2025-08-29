public class setUp {
    public static void main(String[] args) {
        BST.bst.insert1(50);
        BST.bstUser.insert1(50);
        BST.SerializTree();
        BSTSerializer.serializeBST(BST.bst, "bst.ser");
        BSTSerializer.serializeBST(BST.bstUser, "bstuser.ser");
    } 
}
