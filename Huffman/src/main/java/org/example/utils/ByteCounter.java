package org.example.utils;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Analyzes a file by counting the frequency of each byte
 * and calculating its total size.
 *
 * <p>The file is read only once. During the same reading
 * operation, this class calculates both the frequency map
 * and the total number of bytes.</p>
 *
 * <p>The resulting data is immutable after construction.</p>
 */
public class ByteCounter {

    /**
     * Stores the frequency of each distinct byte in the file.
     *
     * <p>The map is unmodifiable after construction.</p>
     */
    private final Map<Byte, Long> frequency;

    /**
     * Stores the total size of the analyzed file in bytes.
     */
    private final long fileSize;

    /**
     * Analyzes the specified file.
     *
     * <p>Reads the file using a buffered input stream and
     * calculates byte frequencies and total file size
     * in a single pass.</p>
     *
     * @param inputFilePath the path of the file to analyze
     * @throws IOException if an error occurs while opening
     *                     or reading the file
     */
    public ByteCounter(Path inputFilePath) throws IOException {

        long fileSize = 0L;
        Map<Byte, Long> frequency = new HashMap<>();

        try (BufferedInputStream bis =
                     new BufferedInputStream(Files.newInputStream(inputFilePath))) {

            byte[] buffer = new byte[8192];
            int bytesRead;

            while ((bytesRead = bis.read(buffer)) != -1) {

                for (int i = 0; i < bytesRead; i++) {

                    byte currentByte = buffer[i];

                    // Increment the frequency of the current byte.
                    frequency.merge(currentByte, 1L, Long::sum);

                    // Increment the total number of bytes.
                    fileSize++;
                }
            }
        }

        // Store the calculated results as immutable object state.
        this.frequency = Collections.unmodifiableMap(frequency);
        this.fileSize = fileSize;
    }

    /**
     * Returns the frequency of each distinct byte.
     *
     * @return an unmodifiable map containing byte frequencies
     */
    public Map<Byte, Long> getFrequency() {
        return this.frequency;
    }

    /**
     * Returns the total size of the analyzed file.
     *
     * @return the file size in bytes
     */
    public long getFileSize() {
        return this.fileSize;
    }
}