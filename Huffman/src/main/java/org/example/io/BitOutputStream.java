package org.example.io;

import java.io.IOException;
import java.io.OutputStream;
import java.util.Objects;

/**
 * Writes individual bits and converts them into bytes before sending them
 * to an underlying output stream.
 *
 * <p>This class provides bit-level writing functionality on top of a regular
 * {@link OutputStream}. Bits are written in Most Significant Bit (MSB) first
 * order, meaning that each byte is filled from bit 7 down to bit 0.</p>
 *
 * <p>Individual bits are collected until eight bits are available. Once a
 * complete byte is formed, it is written to the underlying output stream.</p>
 *
 * <p>If the stream is flushed while the current byte is incomplete, the
 * remaining bits are padded with zeros before the byte is written.</p>
 *
 * <p>This class is particularly useful for Huffman compression, where
 * encoded data and serialized Huffman trees are represented as bit sequences.</p>
 *
 * @see BitInputStream
 */
public class BitOutputStream implements AutoCloseable {

    /** The byte currently being constructed from individual bits. */
    private byte currentByte = 0;

    /** The position of the next bit to be written, starting from bit 7. */
    private int currentBit = 7;

    /** The underlying output stream. */
    private final OutputStream output;

    /**
     * Creates a BitOutputStream wrapping the specified output stream.
     *
     * @param output the underlying output stream
     * @throws NullPointerException if the provided output stream is null
     */
    public BitOutputStream(OutputStream output) {
        this.output = Objects.requireNonNull(output);
    }

    /**
     * Writes a single bit to the stream.
     *
     * <p>The bit must be either 0 or 1. Bits are written in MSB-first order.
     * Once eight bits have been collected, the resulting byte is written
     * to the underlying output stream automatically.</p>
     *
     * @param bit the bit to write (0 or 1)
     * @throws IllegalArgumentException if the provided value is not 0 or 1
     * @throws IOException if an I/O error occurs while writing
     */
    public void writeBit(int bit) throws IOException {

        if (bit != 0 && bit != 1) {
            throw new IllegalArgumentException("Bit must be 0 or 1");
        }

        currentByte |= (byte) (bit << currentBit);
        currentBit--;

        if (currentBit < 0) {
            output.write(currentByte & 0xFF);

            currentByte = 0;
            currentBit = 7;
        }
    }

    /**
     * Writes any remaining incomplete byte and flushes the underlying stream.
     *
     * <p>If fewer than eight bits have been written since the previous
     * completed byte, the remaining positions are padded with zeros.
     * The resulting byte is then written to the underlying stream.</p>
     *
     * <p>After flushing, the stream is ready to accept additional bits
     * starting at the next byte boundary.</p>
     *
     * @throws IOException if an I/O error occurs while writing or flushing
     */
    public void flush() throws IOException {

        if (currentBit != 7) {
            output.write(currentByte & 0xFF);

            currentByte = 0;
            currentBit = 7;
        }

        output.flush();
    }

    /**
     * Flushes the stream and closes the underlying output stream.
     *
     * <p>Any remaining incomplete byte is padded with zeros and written
     * before the underlying stream is closed.</p>
     *
     * @throws IOException if an I/O error occurs while flushing or closing
     */
    @Override
    public void close() throws IOException {
        flush();
        output.close();
    }
}