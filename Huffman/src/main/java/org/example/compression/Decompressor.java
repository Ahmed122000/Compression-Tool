package org.example.algorithm.huffman;

import java.io.*;
import java.util.HashMap;
import java.util.Map;

public class Decompressor {

    public static void decompressFile(String compressedFile, String decompressedFile) throws IOException, ClassNotFoundException {

        try(ObjectInputStream input = new ObjectInputStream(new FileInputStream(compressedFile));
        OutputStream out = new FileOutputStream(decompressedFile)) {

            //get the real file size
            long fileSize = input.readLong();
            //read the inverse huffman codes map
            Map<String, Byte> codesWords = (HashMap<String, Byte>) input.readObject();

            //buffer to read the bytes from the file into it
            byte[] readBuffer = new byte[500];

            //buffer to save some bytes before writing it to the output file (the decompressed version)
            byte[] outputBuffer = new byte[2000];

            int outputBytesIndex = 0;
            int bytesRead;

            StringBuilder curr = new StringBuilder();
            long decompressedBytes = 0;

            while (decompressedBytes < fileSize && (bytesRead = input.read(readBuffer)) != -1) {

                for (int i = 0; i < bytesRead && decompressedBytes < fileSize; i++) {
                    byte b = readBuffer[i];

                    String str = String.format("%8s", Integer.toBinaryString(b & 0xFF)).replace(' ', '0');
                    for (int j = 0; j < str.length(); j++) {
                        curr.append(str.charAt(j));
                        if (codesWords.containsKey(String.valueOf(curr))) {
                            byte by = codesWords.get(String.valueOf(curr));

                            if (outputBuffer.length - outputBytesIndex < 1) {
                                out.write(outputBuffer, 0, outputBytesIndex);
                                outputBytesIndex = 0;
                            }

                            outputBuffer[outputBytesIndex] = by;
                            outputBytesIndex += 1;
                            decompressedBytes ++;
                            if(decompressedBytes == fileSize)
                                break;
                            curr = new StringBuilder();
                        }
                    }
                }
            }
            out.write(outputBuffer, 0, outputBytesIndex);
            if(decompressedBytes != fileSize)
                throw new IOException("Incomplete decompression");
        }
    }
}
