package org.example.compression;

import org.example.header.HuffmanTreeSerializer;
import org.example.io.BitInputStream;
import org.example.utils.Node;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.NotDirectoryException;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class Decompressor {

    private final HuffmanTreeSerializer serializer;

    public Decompressor() {
        this.serializer = new HuffmanTreeSerializer();
    }

    public void decompressFile(
            Path compressedFilePath,
            Path decompressedFileDir
    ) throws IOException {

        validatePaths(compressedFilePath, decompressedFileDir);

        // Determine the desired final output filename.
        Path desiredOutputPath = formatOutputFilePath(
                compressedFilePath,
                decompressedFileDir
        );

        // Create a temporary file in the output directory.
        Path temporaryPath = Files.createTempFile(
                decompressedFileDir,
                ".sah-decompress-",
                ".tmp"
        );

        boolean completed = false;

        try {

            try (DataInputStream dis = new DataInputStream(
                    new BufferedInputStream(
                            Files.newInputStream(compressedFilePath)
                    )
            )) {

                // Read the original file size.
                long fileSize = dis.readLong();

                if (fileSize < 0) {
                    throw new IOException(
                            "Invalid original file size in compressed file"
                    );
                }

                // Handle empty files.
                if (fileSize == 0) {
                    // The temporary file is already empty.
                } else {

                    // Reconstruct the Huffman tree.
                    BitInputStream bis = new BitInputStream(dis);

                    Node root = serializer.deserialize(bis);

                    if (root == null) {
                        throw new IOException(
                                "Invalid Huffman tree or corrupted compressed data"
                        );
                    }

                    try (BufferedOutputStream bos =
                                 new BufferedOutputStream(
                                         Files.newOutputStream(
                                                 temporaryPath,
                                                 StandardOpenOption.WRITE,
                                                 StandardOpenOption.TRUNCATE_EXISTING
                                         )
                                 )) {

                        // Handle files containing only one distinct byte.
                        if (root.getLeft() == null &&
                                root.getRight() == null) {

                            for (long i = 0; i < fileSize; i++) {
                                bos.write(root.getB());
                            }

                        } else {

                            decodePayload(
                                    bis,
                                    bos,
                                    root,
                                    fileSize
                            );
                        }
                    }
                }
            }

            // Publish the completed output without overwriting anything.
            moveToAvailablePath(
                    temporaryPath,
                    desiredOutputPath
            );

            completed = true;

        } finally {

            // Remove incomplete output if decompression failed.
            if (!completed) {
                Files.deleteIfExists(temporaryPath);
            }
        }
    }

    private void decodePayload(
            BitInputStream bis,
            BufferedOutputStream bos,
            Node root,
            long originalFileSize
    ) throws IOException {

        long remainingBytes = originalFileSize;

        Node currentNode = root;

        while (remainingBytes > 0) {

            int bit = bis.readBit();

            if (bit == -1) {
                throw new EOFException(
                        "Compressed file ended before decompression was complete"
                );
            }

            if (bit == 0) {
                currentNode = currentNode.getLeft();
            } else {
                currentNode = currentNode.getRight();
            }

            if (currentNode == null) {
                throw new IOException(
                        "Invalid Huffman tree or corrupted compressed data"
                );
            }

            // A leaf represents one decoded byte.
            if (currentNode.getLeft() == null &&
                    currentNode.getRight() == null) {

                bos.write(currentNode.getB());

                remainingBytes--;

                // Start decoding the next symbol.
                currentNode = root;
            }
        }
    }

    private void validatePaths(Path input, Path outputDir)
            throws IOException {

        if (input == null || !Files.isRegularFile(input)) {
            throw new IOException(
                    "Input path is not a regular file: " + input
            );
        }

        if (outputDir == null || !Files.isDirectory(outputDir)) {
            throw new NotDirectoryException(
                    "Output path is not a directory: " + outputDir
            );
        }
    }

    /**
     * Generates the output filename.
     *
     * archive.zip.hc becomes archive.zip_decompressed
     */
    private Path formatOutputFilePath(
            Path inputFile,
            Path outputDir
    ) {

        String inputFileName = inputFile.getFileName().toString();

        if (!inputFileName.endsWith(".hc")) {
            throw new IllegalArgumentException(
                    "Unsupported compressed file extension: " + inputFileName
            );
        }

        String originalName = inputFileName.substring(
                0,
                inputFileName.length() - 3
        );

        return outputDir.resolve(originalName + "_decompressed");
    }

    /**
     * Moves the completed temporary file to an available filename.
     *
     * Examples:
     * archive.zip_decompressed
     * archive.zip_decompressed(1)
     * archive.zip_decompressed(2)
     */
    private Path moveToAvailablePath(
            Path temporaryPath,
            Path desiredPath
    ) throws IOException {

        String originalName = desiredPath.getFileName().toString();

        int copies = 0;

        while (true) {

            Path candidate;

            if (copies == 0) {
                candidate = desiredPath;
            } else {
                candidate = desiredPath.resolveSibling(
                        originalName + "(" + copies + ")"
                );
            }

            try {
                // No REPLACE_EXISTING: an existing file is never replaced.
                return Files.move(temporaryPath, candidate);

            } catch (FileAlreadyExistsException e) {
                copies++;
            }
        }
    }
}