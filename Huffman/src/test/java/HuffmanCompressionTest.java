import org.example.compression.Compressor;
import org.example.compression.Decompressor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class HuffmanCompressionTest {

    @TempDir
    Path tempDir;

    private final Compressor compressor = new Compressor();
    private final Decompressor decompressor = new Decompressor();

    @Test
    void shouldCompressAndDecompressNormalFile() throws IOException {

        // Arrange
        Path originalFile = tempDir.resolve("sample.txt");

        String originalContent =
                "Huffman compression is a lossless compression algorithm.";

        Files.writeString(originalFile, originalContent);

        // Act - Compress
        compressor.compressFile(originalFile, tempDir);

        Path compressedFile = tempDir.resolve("sample.txt.hc");

        // Assert compression
        assertTrue(Files.exists(compressedFile));
        assertTrue(Files.size(compressedFile) > 0);

        // Act - Decompress
        decompressor.decompressFile(compressedFile, tempDir);

        Path decompressedFile =
                tempDir.resolve("sample.txt_decompressed");

        // Assert decompression
        assertTrue(Files.exists(decompressedFile));

        assertArrayEquals(
                Files.readAllBytes(originalFile),
                Files.readAllBytes(decompressedFile)
        );
    }

    @Test
    void shouldCompressAndDecompressEmptyFile() throws IOException {

        // Arrange
        Path originalFile = tempDir.resolve("empty.txt");
        Files.createFile(originalFile);

        // Act
        compressor.compressFile(originalFile, tempDir);

        Path compressedFile = tempDir.resolve("empty.txt.hc");

        decompressor.decompressFile(compressedFile, tempDir);

        Path decompressedFile =
                tempDir.resolve("empty.txt_decompressed");

        // Assert
        assertTrue(Files.exists(compressedFile));
        assertTrue(Files.exists(decompressedFile));

        assertEquals(0, Files.size(decompressedFile));
    }

    @Test
    void shouldCompressAndDecompressSingleSymbolFile() throws IOException {

        // Arrange
        Path originalFile = tempDir.resolve("repeated.txt");

        String originalContent = "AAAAAAAAAAAAAAAAAAAAAAAAAAAA";

        Files.writeString(originalFile, originalContent);

        // Act
        compressor.compressFile(originalFile, tempDir);

        Path compressedFile = tempDir.resolve("repeated.txt.hc");

        decompressor.decompressFile(compressedFile, tempDir);

        Path decompressedFile =
                tempDir.resolve("repeated.txt_decompressed");

        // Assert
        assertArrayEquals(
                Files.readAllBytes(originalFile),
                Files.readAllBytes(decompressedFile)
        );
    }
}