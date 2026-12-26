package org.example.utils;

/**
 * Represents a node in the Huffman binary tree.
 *
 * <p>Each node stores a byte value, its frequency, and references
 * to its left and right children.</p>
 *
 * <p>There are two types of nodes:</p>
 * <ul>
 *     <li>Leaf nodes: represent actual bytes from the input file.
 *     They have no children.</li>
 *     <li>Internal nodes: represent the combined frequency of
 *     their children and are used to construct the Huffman tree.</li>
 * </ul>
 *
 * <p>Nodes are immutable after construction.</p>
 */
public class Node implements Comparable<Node> {

    private final byte b;
    private final long freq;
    private final Node left;
    private final Node right;


    /**
     * Constructs a leaf node representing an actual byte.
     *
     * @param b the byte value represented by this node
     * @param freq the frequency of this byte in the input file
     */
    public Node(byte b, long freq) {
        this.b = b;
        this.freq = freq;
        this.left = null;
        this.right = null;
    }

    /**
     * Constructs an internal node with two children.
     *
     * @param b an unused byte value for internal nodes
     * @param left the left child
     * @param right the right child
     * @param freq the combined frequency of both children
     */
    public Node(byte b, Node left, Node right, long freq) {
        this.b = b;
        this.left = left;
        this.right = right;
        this.freq = freq;
    }

    /**
     * Returns the byte value represented by this node.
     *
     * @return the byte value
     */
    public byte getB() {
        return b;
    }

    /**
     * Returns the frequency associated with this node.
     *
     * @return the frequency
     */
    public long getFreq() {
        return freq;
    }

    /**
     * Returns the left child.
     *
     * @return the left child, or null if this is a leaf node
     */
    public Node getLeft() {
        return left;
    }

    /**
     * Returns the right child.
     *
     * @return the right child, or null if this is a leaf node
     */
    public Node getRight() {
        return right;
    }

    /**
     * Compares two nodes according to their frequencies.
     *
     * <p>This ordering allows Java's PriorityQueue to retrieve
     * the node with the lowest frequency first, as required
     * by the Huffman tree construction algorithm.</p>
     *
     * @param other the node to compare against
     * @return a negative value, zero, or a positive value
     *         depending on the frequency comparison
     */
    @Override
    public int compareTo(Node other) {
        return Long.compare(this.freq, other.freq);
    }
}
