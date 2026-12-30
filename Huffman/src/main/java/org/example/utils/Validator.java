package org.example.utils;

import java.nio.file.Files;
import java.nio.file.Path;

public class Validator {

    public boolean isValidInputFilePath(Path filePath){
        return filePath != null && Files.exists(filePath) && Files.isRegularFile(filePath) ;
    }

    public boolean isValidOutputDirectory(Path outputDirectory){
        return outputDirectory != null && Files.isDirectory(outputDirectory);
    }

    public boolean isValidDecompressedFile(Path filePath){
        return filePath != null && Files.isRegularFile(filePath) && filePath.getFileName().endsWith(".hc");
    }
}