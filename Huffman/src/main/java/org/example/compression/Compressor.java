package org.example.compression;

import org.example.header.HuffmanTreeSerializer;
import org.example.io.BitOutputStream;
import org.example.utils.ByteCounter;
import org.example.utils.Encoder;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.NotDirectoryException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.Map;

public class Compressor {

    private long originalFileSize;
    private long compressedFileSize;

    private final HuffmanTreeSerializer serializer;

    public Compressor() {
        this.serializer = new HuffmanTreeSerializer();
    }

    public void compressFile(Path filePath, Path compressFileDir)
            throws IOException {

        // Reset previous operation's results.
        originalFileSize = 0;
        compressedFileSize = 0;

        validatePaths(filePath, compressFileDir);

        // First pass: count byte frequencies.
        ByteCounter counter = new ByteCounter(filePath);

        Encoder encoder = new Encoder(counter.getFrequency());
        encoder.encode();

        originalFileSize = counter.getFileSize();

        Map<Byte, String> codes = encoder.getHuffmanCodes();

        // Generate the desired final filename.
        Path desiredOutputPath = compressFileDir.resolve(
                filePath.getFileName() + ".hc"
        );

        // Create a temporary file in the same output directory.
        // This ensures the final move stays on the same filesystem.
        Path temporaryPath = Files.createTempFile(
                compressFileDir,
                ".sah-compress-",
                ".tmp"
        );

        boolean completed = false;

        try {

            // Second pass: write the compressed data.
            try (DataOutputStream dos = new DataOutputStream(
                    new BufferedOutputStream(
                            Files.newOutputStream(
                                    temporaryPath,
                                    StandardOpenOption.WRITE,
                                    StandardOpenOption.TRUNCATE_EXISTING
                            )
                    )
            )) {

                // Write the original file size.
                dos.writeLong(originalFileSize);

                BitOutputStream bos = new BitOutputStream(dos);

                // Write the Huffman tree.
                serializer.serialize(
                        encoder.getHuffmanTreeRoot(),
                        bos
                );

                // Encode the original file.
                long bytesProcessed = 0;

                try (BufferedInputStream bis = new BufferedInputStream(
                        Files.newInputStream(filePath)
                )) {

                    byte[] buffer = new byte[8192];
                    int bytesRead;

                    while ((bytesRead = bis.read(buffer)) != -1) {

                        for (int i = 0; i < bytesRead; i++) {

                            String code = codes.get(buffer[i]);

                            // The input may have changed since the first pass.
                            if (code == null) {
                                throw new IOException(
                                        "Input file changed during compression"
                                );
                            }

                            for (int j = 0; j < code.length(); j++) {
                                bos.writeBit(
                                        code.charAt(j) == '0' ? 0 : 1
                                );
                            }
                        }

                        bytesProcessed += bytesRead;
                    }
                }

                // Detect a file that became shorter during compression.
                if (bytesProcessed != originalFileSize) {
                    throw new IOException(
                            "Input file changed during compression"
                    );
                }

                // Write any remaining bits.
                bos.flush();
            }

            // Publish the completed file without overwriting anything.
            Path finalOutputPath = moveToAvailablePath(
                    temporaryPath,
                    desiredOutputPath
            );

            completed = true;
            compressedFileSize = Files.size(finalOutputPath);



        } finally {

            // Remove the temporary file if the operation failed.
            if (!completed) {
                Files.deleteIfExists(temporaryPath);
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
     * Moves the completed temporary file to an available filename.
     *
     * If the desired filename already exists, numbered alternatives
     * are generated:
     *
     * file.txt.hc
     * file.txt(1).hc
     * file.txt(2).hc
     */
    private Path moveToAvailablePath(Path temporaryPath, Path desiredPath)
            throws IOException {

        String originalName = desiredPath.getFileName().toString();

        int extensionIndex = originalName.lastIndexOf(".hc");

        String baseName = originalName.substring(0, extensionIndex);
        String extension = originalName.substring(extensionIndex);

        int copies = 0;

        while (true) {

            Path candidate;

            if (copies == 0) {
                candidate = desiredPath;
            } else {
                candidate = desiredPath.resolveSibling(
                        baseName + "(" + copies + ")" + extension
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

    public long getOriginalFileSize() {
        return originalFileSize;
    }

    public long getCompressedFileSize() {
        return compressedFileSize;
    }
}