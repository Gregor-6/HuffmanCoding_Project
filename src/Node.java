//
// A Node for building the Trie and encoding
//

public class Node implements Comparable<Node> {

    //#region Variables

    private boolean isLeaf = true;

    private char[] c;
    private int count;

    private Node leftChild = null;
    private Node rightChild = null;

    //#endregion Variables

    //#region Constructors

    Node(char _c, int _count) {
        c = new char[1]; c[0] = _c;
        count = _count;
    }

    Node(char[] _c, int _count) {
        c = _c;
        count = _count;
    }

    //#endregion Constructors

    //#region Getters and Setters

    // Is this node a parent or a leaf?
    public boolean isLeaf() {
        return isLeaf;
    }

    public void setAsParent() {
        isLeaf = false;
    }

    // Get the number of occurences
    public int getCount() {
        return count;
    }

    // Get the character array
    public char[] getContents() {
        return c;
    }

    public Node getLeftChild() {
        return leftChild;
    }

    public void setLeftChild(Node _node) {
        leftChild = _node;
    }

    public Node getRightChild() {
        return rightChild;
    }

    public void setRightChild(Node _node) {
        rightChild = _node;
    }

    //#endregion Getters and Setters

    //#region Interaction

    // For combining nodes into one.
    public Node combineWith(Node _node) {
        int newCount = count + _node.getCount();

        char[] c2 = _node.getContents();
        char[] newC = new char[c.length + c2.length];
        
        int i = 0;
        for (; i < c.length; i++) {
            newC[i] = c[i];
        }

        for (int j = 0; i < newC.length; i++, j++) {
            newC[i] = c2[j];
        }

        Node newNode = new Node(newC, newCount);

        newNode.setLeftChild(this);
        newNode.setRightChild(_node);
        newNode.setAsParent();

        return newNode;
    }

    // Comparison between two nodes, for PriorityQueue
    @Override public int compareTo(Node _node) {
        return Integer.compare(count, _node.getCount());
    }

    // Print as string
    public String toString() {
        String ts = ("\nNode Contents: " + c[0]);

        for (int i = 1; i < c.length; i++) {
            ts = ts + ", " + c[i];
        }

        ts = ts + ("\nNode size: " + count + "\n");

        return ts;
    }

    //#endregion Interaction

}
