package org.example.io;

import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;

/**
 * Reads individual bits and reconstructs bytes from an underlying input stream.
 *
 * <p>This class provides bit-level reading functionality on top of a regular
 * {@link InputStream}. It reads bits in Most Significant Bit (MSB) first order,
 * meaning that each byte is consumed from bit 7 down to bit 0.</p>
 *
 * <p>It supports reading individual bits using {@link #readBit()} and
 * reconstructing bytes from eight consecutive bits using
 * {@link #readByte()}.</p>
 *
 * <p>This class is particularly useful for Huffman decompression, where
 * encoded data and serialized Huffman trees are represented as bit sequences.</p>
 *
 * @see BitOutputStream
 */
public class BitInputStream implements AutoCloseable {

    /** The currently loaded byte from the underlying input stream. */
    private int currentByte = -1;

    /** Number of unread bits remaining in the current byte. */
    private int bitsRemaining = 0;

    /** The underlying input stream. */
    private final InputStream input;

    /**
     * Creates a BitInputStream wrapping the specified input stream.
     *
     * @param inputStream the underlying input stream
     * @throws NullPointerException if the provided input stream is null
     */
    public BitInputStream(InputStream inputStream) {
        this.input = Objects.requireNonNull(inputStream);
    }

    /**
     * Reads the next individual bit from the stream.
     *
     * <p>Bits are read in MSB-first order. A new byte is loaded from the
     * underlying input stream whenever all bits of the current byte have
     * been consumed.</p>
     *
     * @return the next bit (0 or 1), or -1 if the end of the stream is reached
     * @throws IOException if an I/O error occurs while reading
     */
    public int readBit() throws IOException {

        if (bitsRemaining == 0) {
            currentByte = input.read();
            bitsRemaining = 8;
        }

        if (currentByte == -1) {
            return -1;
        }

        bitsRemaining--;

        return (currentByte >> bitsRemaining) & 1;
    }

    /**
     * Reads eight consecutive bits and reconstructs them into a byte value.
     *
     * <p>The method reads bits using {@link #readBit()}, allowing the
     * reconstructed byte to span multiple physical bytes in the underlying
     * input stream.</p>
     *
     * @return the reconstructed byte value (0–255), or -1 if no bits remain
     * @throws EOFException if the stream ends before all eight bits are read
     * @throws IOException if an I/O error occurs while reading
     */
    public int readByte() throws IOException {

        int result = 0;

        for (int i = 0; i < 8; i++) {

            int bit = readBit();

            if (bit < 0) {
                if (i == 0) {
                    return -1;
                }

                throw new EOFException();
            }

            result = (result << 1) | bit;
        }

        return result;
    }

    /**
     * Aligns the input stream to the next byte boundary.
     *
     * <p>Discards any unread bits remaining in the currently loaded byte
     * by resetting the remaining bit count to zero. The next read
     * operation will load a new byte from the underlying input stream.</p>
     *
     * <p>This method does not consume additional bytes from the underlying
     * stream. It is useful when transitioning between bit-level sections
     * that are padded to byte boundaries, such as the Huffman tree and
     * compressed payload.</p>
     */
    public void alignBytes() {
        bitsRemaining = 0;
    }

    /**
     * Closes the underlying input stream and releases its resources.
     *
     * @throws IOException if an I/O error occurs while closing the stream
     */
    @Override
    public void close() throws IOException {
        input.close();
    }
}