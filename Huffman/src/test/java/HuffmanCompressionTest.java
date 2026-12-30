import org.example.compression.Compressor;
import org.example.compression.Decompressor;
import org.example.utils.ByteCounter;
import org.example.utils.Encoder;
import org.example.utils.HeaderMaker;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Hashtable;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class HuffmanCompressionTest {

    @TempDir
    public Path tempDir;

    @Test
    public void testHuffmanCompression() {
        try{
            Path tempFile = Files.createTempFile("testHuffmanCompression", ".txt");
            assertEquals(0, Files.size(tempFile));

            ByteCounter bc = new ByteCounter(tempFile);
            Encoder huffmanEncoder = new Encoder(bc.getFrequency());
            huffmanEncoder.encode();
            Map<Byte, String> codes = huffmanEncoder.getHuffmanCodes();

            HeaderMaker headerMaker = new HeaderMaker(codes);
            Compressor compressor = new Compressor();

            compressor.compressFile(tempFile, tempDir);

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
