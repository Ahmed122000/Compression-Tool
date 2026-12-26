package org.example.controller;

import org.example.compression.Compressor;
import org.example.compression.Decompressor;

import java.io.IOException;
import java.nio.file.Path;

/**
 * Coordinates compression and decompression operations.
 *
 * <p>Delegates the actual processing to {@link Compressor}
 * and {@link Decompressor}, keeping the application interface
 * independent of the compression implementation.</p>
 */
public class CompressionController {

    private final Compressor compressor;
    private final Decompressor decompressor;

    /**
     * Creates a controller with its required processing components.
     */
    public CompressionController() {
        this.compressor = new Compressor();
        this.decompressor = new Decompressor();
    }

    /**
     * Compresses the specified input file.
     *
     * @param inputFile path to the file to compress
     * @param outputDirectory directory where the compressed file will be saved
     * @throws IOException if compression fails
     */
    public void compress(Path inputFile, Path outputDirectory) throws IOException {
        compressor.compressFile(inputFile, outputDirectory);
    }

    /**
     * Decompresses the specified compressed file.
     *
     * @param inputFile path to the compressed file
     * @param outputDirectory directory where the decompressed file will be saved
     * @throws IOException if decompression fails
     */
    public void decompress(Path inputFile, Path outputDirectory) throws IOException {
        decompressor.decompressFile(inputFile, outputDirectory);
    }
}