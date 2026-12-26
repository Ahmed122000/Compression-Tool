package org.example.utils;

import org.example.compression.Compressor;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * Constructs a Huffman binary tree and generates Huffman codes
 * using the byte frequencies calculated from an input file.
 *
 * <p>The encoder uses a priority queue to construct the Huffman
 * tree, then traverses the tree to generate a unique binary
 * code for each byte.</p>
 *
 * <p>The generated tree is retained so it can be serialized
 * into the compressed file header and later reconstructed
 * during decompression.</p>
 *
 * <p>This class is responsible only for tree construction and
 * code generation. Actual file compression is handled by
 * {@link Compressor}.</p>
 */
public class Encoder {

    /**
     * Stores the generated Huffman code for each byte.
     */
    private final Map<Byte, String> huffmanCodes;

    /**
     * Stores an immutable copy of the input byte frequencies.
     */
    private final Map<Byte, Long> freq;

    /**
     * Stores the root of the generated Huffman tree.
     */
    private Node huffmanTreeRoot;

    /**
     * Creates an encoder using the provided byte frequencies.
     *
     * @param freq a map containing each byte and its frequency
     * @throws IllegalArgumentException if the map is null,
     *         or contains null entries or non-positive frequencies
     */
    public Encoder(Map<Byte, Long> freq) {

        if (freq == null) {
            throw new IllegalArgumentException("Frequency map cannot be null");
        }

        for (Map.Entry<Byte, Long> entry : freq.entrySet()) {
            if (entry.getKey() == null ||
                    entry.getValue() == null ||
                    entry.getValue() <= 0) {
                throw new IllegalArgumentException(
                        "Frequency map contains invalid entries"
                );
            }
        }

        this.freq = Map.copyOf(freq);
        this.huffmanCodes = new HashMap<>();
    }

    /**
     * Constructs the Huffman binary tree using a min-priority queue.
     *
     * <p>Each distinct byte initially represents a leaf node.
     * The algorithm repeatedly removes the two nodes with
     * the lowest frequencies and combines them into a new
     * internal node.</p>
     *
     * <p>The process continues until only one node remains,
     * which becomes the root of the Huffman tree.</p>
     *
     * @return the root of the Huffman tree, or null if
     *         the frequency map is empty
     */
    private Node createHuffmanTree() {

        PriorityQueue<Node> heap = new PriorityQueue<>();

        // Create a leaf node for every distinct byte.
        for (Map.Entry<Byte, Long> entry : freq.entrySet()) {
            Node node = new Node(entry.getKey(), entry.getValue());
            heap.add(node);
        }

        // Combine the two nodes with the lowest frequencies.
        while (heap.size() > 1) {

            Node left = heap.poll();
            Node right = heap.poll();

            long combinedFrequency =
                    left.getFreq() + right.getFreq();

            Node parent = new Node(
                    (byte) 0,
                    left,
                    right,
                    combinedFrequency
            );

            heap.add(parent);
        }

        // Return the root, or null for an empty input.
        return heap.poll();
    }

    /**
     * Constructs the Huffman tree and generates codes for all bytes.
     *
     * <p>The method first constructs the Huffman tree and retains
     * its root, then traverses it recursively:</p>
     *
     * <ul>
     *     <li>Moving left appends '0' to the current code.</li>
     *     <li>Moving right appends '1' to the current code.</li>
     *     <li>Reaching a leaf stores the generated code.</li>
     * </ul>
     *
     * <p>If the tree contains only one leaf node, the byte
     * receives the code "0" instead of an empty code.</p>
     *
     * <p>Calling this method multiple times regenerates the tree
     * and codes without retaining previous results.</p>
     */
    public void encode() {

        huffmanCodes.clear();

        this.huffmanTreeRoot = createHuffmanTree();

        generateCodes(huffmanTreeRoot, "");
    }

    /**
     * Traverses the Huffman tree recursively to generate codes.
     *
     * @param head the current node
     * @param code the binary code generated along the current path
     */
    private void generateCodes(Node head, String code) {

        if (head == null) {
            return;
        }

        // A leaf node represents an actual byte.
        if (head.getLeft() == null && head.getRight() == null) {

            // Handle files containing only one distinct byte.
            String finalCode = code.isEmpty() ? "0" : code;

            huffmanCodes.put(head.getB(), finalCode);

        } else {

            // Traverse the left subtree using bit 0.
            generateCodes(head.getLeft(), code + "0");

            // Traverse the right subtree using bit 1.
            generateCodes(head.getRight(), code + "1");
        }
    }

    /**
     * Returns the generated Huffman codes.
     *
     * <p>The returned map is unmodifiable to prevent external
     * modifications to the encoder's internal state.</p>
     *
     * @return an unmodifiable map of byte values to Huffman codes
     */
    public Map<Byte, String> getHuffmanCodes() {
        return Collections.unmodifiableMap(huffmanCodes);
    }

    /**
     * Returns the root of the generated Huffman tree.
     *
     * <p>The tree is available after calling {@link #encode()}.
     * Returns null if encoding has not been performed or if the
     * frequency map is empty.</p>
     *
     * @return the root of the Huffman tree, or null
     */
    public Node getHuffmanTreeRoot() {
        return this.huffmanTreeRoot;
    }
}