package org.example.compression;

import org.example.header.HuffmanTreeSerializer;
import org.example.io.BitOutputStream;
import org.example.utils.ByteCounter;
import org.example.utils.Encoder;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.NotDirectoryException;
import java.nio.file.Path;
import java.util.Map;

/**
 * Compresses files using the Huffman coding algorithm.
 *
 * <p>The compression process consists of several stages:</p>
 * <ol>
 *     <li>Count the frequency of each byte in the input file.</li>
 *     <li>Build the Huffman tree and generate the corresponding codes.</li>
 *     <li>Write the original file size as metadata.</li>
 *     <li>Serialize the Huffman tree into a compact bit-level representation.</li>
 *     <li>Read the original file and replace each byte with its Huffman code.</li>
 *     <li>Write the encoded bits to the compressed output file.</li>
 * </ol>
 *
 * <p>The compressed file format consists of:</p>
 * <ul>
 *     <li>An 8-byte header containing the original file size.</li>
 *     <li>The serialized Huffman tree, padded to a byte boundary.</li>
 *     <li>The compressed payload, padded to a byte boundary.</li>
 * </ul>
 *
 * <p>The original file is read twice. The first pass calculates byte
 * frequencies, which are required to construct the Huffman tree.
 * The second pass encodes the file using the generated Huffman codes.</p>
 *
 * @see ByteCounter
 * @see Encoder
 * @see HuffmanTreeSerializer
 * @see BitOutputStream
 */
public class Compressor {

    private long originalFileSize;
    private long compressedFileSize;

    private final HuffmanTreeSerializer serializer;
    private final byte[] buffer = new byte[8192];

    /**
     * Creates a new compressor and initializes its Huffman tree serializer.
     */
    public Compressor() {
        this.serializer = new HuffmanTreeSerializer();
    }

    /**
     * Compresses the specified input file and saves the result
     * in the specified output directory.
     *
     * <p>The output file is created using the original filename
     * followed by the {@code .hc} extension.</p>
     *
     * <p>The original file size is written first using a
     * {@link DataOutputStream}. The Huffman tree and compressed
     * payload are then written through a {@link BitOutputStream}
     * wrapping the same output stream.</p>
     *
     * <p>The bit stream is flushed after encoding to ensure that
     * any remaining bits are written as a complete byte, with
     * unused positions padded with zeros.</p>
     *
     * @param filePath the path of the input file to compress
     * @param compressFileDir the directory where the compressed
     *                        file will be created
     * @throws IOException if the input path is not a regular file,
     *                     the output path is not a directory,
     *                     or an I/O error occurs during compression
     */
    public void compressFile(Path filePath, Path compressFileDir) throws IOException {
        if (!Files.isRegularFile(filePath)) {
            throw new IOException("Input path is not a regular file: " + filePath);
        }

        if (!Files.isDirectory(compressFileDir)) {
            throw new NotDirectoryException(
                    "Path: " + compressFileDir + " is not a directory"
            );
        }

        Path outputPath = compressFileDir.resolve(filePath.getFileName() + ".hc");
        int copies = 1;
        while(Files.exists(outputPath)){
            outputPath = compressFileDir.resolve(
                    filePath.getFileName()+ ("("+ (copies++) + ").hc" ));
        }

        if (Files.exists(outputPath)) {
            outputPath = compressFileDir.resolve(
                    filePath.getFileName() + "(1).hc"
            );
        }
        ByteCounter counter = new ByteCounter(filePath);
        Encoder encoder = new Encoder(counter.getFrequency());
        encoder.encode();

        this.originalFileSize = counter.getFileSize();
        Map<Byte, String> codes = encoder.getHuffmanCodes();

        try (DataOutputStream dos = new DataOutputStream(
                new BufferedOutputStream(Files.newOutputStream(outputPath)))) {

            dos.writeLong(originalFileSize);

            BitOutputStream bos = new BitOutputStream(dos);
            serializer.serialize(encoder.getHuffmanTreeRoot(), bos);

            try (BufferedInputStream bis = new BufferedInputStream(
                    Files.newInputStream(filePath))) {

                int bytesRead;

                while ((bytesRead = bis.read(buffer)) != -1) {
                    for (int i = 0; i < bytesRead; i++) {
                        String code = codes.get(buffer[i]);

                        for (char bit : code.toCharArray()) {
                            bos.writeBit(bit == '0' ? 0 : 1);
                        }
                    }
                }
            }

            bos.flush();
        }

        this.compressedFileSize = Files.size(outputPath);
    }

    /**
     * Returns the size of the original file in bytes.
     *
     * @return the original file size in bytes
     */
    public long getOriginalFileSize() {
        return this.originalFileSize;
    }

    /**
     * Returns the size of the compressed file in bytes.
     *
     * @return the compressed file size in bytes
     */
    public long getCompressedFileSize() {
        return this.compressedFileSize;
    }
}