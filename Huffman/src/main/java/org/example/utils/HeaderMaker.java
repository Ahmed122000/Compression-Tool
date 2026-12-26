package org.example.utils;

import java.util.HashMap;
import java.util.Map;

/**
 * Responsible for creating the Huffman header required
 * during decompression.
 *
 * <p>The encoder generates a mapping between byte values
 * and their Huffman codes. This class reverses that mapping
 * so the decompressor can identify the original byte when
 * it encounters a matching Huffman code.</p>
 *
 * <p>Example:
 * <pre>
 * Original mapping:
 * A -> 0
 * B -> 10
 * C -> 11
 *
 * Generated header:
 * 0  -> A
 * 10 -> B
 * 11 -> C
 * </pre>
 * </p>
 */
public class HeaderMaker {

    /**
     * Stores the original Huffman mapping.
     * The map is immutable after construction.
     */
    private final Map<Byte, String> codes;

    /**
     * Creates a HeaderMaker using the generated Huffman codes.
     *
     * @param codes a mapping between byte values and Huffman codes
     */
    public HeaderMaker(Map<Byte, String> codes) {
        if (codes == null) {
            throw new IllegalArgumentException("Huffman codes cannot be null");
        }

        this.codes = Map.copyOf(codes);
    }

    /**
     * Creates the reverse Huffman mapping required by the decompressor.
     *
     * @return a new map containing Huffman codes as keys
     *         and their corresponding original bytes as values
     */
    public Map<String, Byte> createHeader() {

        Map<String, Byte> header = new HashMap<>();

        for (Map.Entry<Byte, String> entry : codes.entrySet()) {
            header.put(entry.getValue(), entry.getKey());
        }

        return header;
    }
}