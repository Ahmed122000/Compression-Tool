package org.example.utils;

import java.io.*;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;


public class ByteCounter{
    private Map<Byte, Long> frequency;
    private long fileSize;

    /**
     * Responsible for reading the file and count the frequency of each byte in the file
     * @param filePath the file path to read
     * @throws IOException in case there is any error with file/file path
     */

    public void countBytesFrequency(String filePath) throws IOException {
        fileSize = 0L;
        frequency = new HashMap<>();
        try (BufferedInputStream bis = new BufferedInputStream(new FileInputStream(filePath))){
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = bis.read(buffer)) != -1) {
                for(int i =0; i < bytesRead; i++){
                    frequency.put(buffer[i], (frequency.getOrDefault(buffer[i], 0L)+1));
                    fileSize++;
                }
            }
        }
    }

    public Map<Byte, Long> getFrequency(){
        return Collections.unmodifiableMap(this.frequency);
    }

    public long getFileSize(){
        return this.fileSize;
    }
}
