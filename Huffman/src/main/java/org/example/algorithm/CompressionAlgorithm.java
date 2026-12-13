package org.example.algorithm;

import java.io.File;

public interface CompressionAlgorithm {

    void compress(File input, File output);

    void decompress(File input, File output);

}
