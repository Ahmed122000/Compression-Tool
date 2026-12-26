package org.example.header;

import org.example.io.BitInputStream;
import org.example.io.BitOutputStream;
import org.example.utils.Node;

import java.io.EOFException;
import java.io.IOException;

/**
 * Serializes and deserializes Huffman trees using a compact bit-level format.
 *
 * <p>The tree is serialized using preorder traversal (Root, Left, Right).
 * Each node is represented using a marker bit:
 *
 * <ul>
 *     <li>0: Leaf node, followed by its 8-bit byte value.</li>
 *     <li>1: Internal node, followed by its left and right subtrees.</li>
 * </ul>
 *
 * <p>The serialized tree is padded to the next byte boundary before the
 * compressed payload is written.
 *
 * @see Node
 * @see BitInputStream
 * @see BitOutputStream
 */
public class HuffmanTreeSerializer {

    /**
     * Serializes a Huffman tree using preorder traversal.
     *
     * <p>After writing the complete tree, the output stream is flushed
     * to ensure that the next section starts at a byte boundary.
     *
     * @param root the root of the Huffman tree
     * @param output the bit output stream used to write the tree
     * @throws IOException if an I/O error occurs during serialization
     */
    public void serialize(Node root, BitOutputStream output) throws IOException {
        if (root == null) {
            return;
        }

        writeTree(root, output);
        output.flush();
    }

    /**
     * Reconstructs a Huffman tree from its serialized representation.
     *
     * <p>The tree is reconstructed recursively using the marker bits.
     * After reconstruction, the input stream is aligned to the next
     * byte boundary to prepare for reading the compressed payload.
     *
     * @param input the bit input stream containing the serialized tree
     * @return the reconstructed Huffman tree root
     * @throws IOException if the tree is incomplete or an I/O error occurs
     */
    public Node deserialize(BitInputStream input) throws IOException {
        Node root = readNode(input);
        input.alignBytes();
        return root;
    }

    /**
     * Writes a single tree node.
     *
     * <p>A leaf is represented by marker 0 followed by its byte value.
     * An internal node is represented by marker 1.
     *
     * @param node the node to serialize
     * @param output the destination bit stream
     * @throws IOException if the node is null or an I/O error occurs
     */
    private void writeNode(Node node, BitOutputStream output) throws IOException {
        if (node == null) {
            throw new IOException("Cannot serialize a null tree node");
        }

        if (node.getRight() == null && node.getLeft() == null) {
            output.writeBit(0);

            int value = node.getB() & 0xFF;

            for (int i = 7; i >= 0; i--) {
                output.writeBit((value >> i) & 1);
            }
        } else {
            output.writeBit(1);
        }
    }

    /**
     * Recursively writes the Huffman tree using preorder traversal.
     *
     * @param node the current tree node
     * @param output the destination bit stream
     * @throws IOException if an I/O error occurs
     */
    private void writeTree(Node node, BitOutputStream output) throws IOException {
        writeNode(node, output);

        if (node.getLeft() != null) {
            writeTree(node.getLeft(), output);
        }

        if (node.getRight() != null) {
            writeTree(node.getRight(), output);
        }
    }

    /**
     * Reads one node and reconstructs its subtree.
     *
     * <p>If the marker is 0, the next eight bits represent a leaf's byte value.
     * If the marker is 1, the next two recursively reconstructed nodes
     * become the left and right children of an internal node.
     *
     * @param input the source bit stream
     * @return the reconstructed node
     * @throws EOFException if the serialized tree is incomplete
     * @throws IOException if an I/O error occurs
     */
    private Node readNode(BitInputStream input) throws IOException {
        int bit = input.readBit();

        if (bit == 0) {
            int value = input.readByte();

            if (value == -1) {
                throw new EOFException("Unexpected end of Huffman tree");
            }

            return new Node((byte) value, null, null, 0);
        }

        if (bit == 1) {
            return new Node(
                    (byte) -1,
                    readNode(input),
                    readNode(input),
                    0
            );
        }

        throw new EOFException("Unexpected end of Huffman tree");
    }
}