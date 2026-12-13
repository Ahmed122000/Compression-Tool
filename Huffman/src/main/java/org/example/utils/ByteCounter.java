package org.example.utils;

import java.io.*;
import java.util.Hashtable;


public class ByteCounter{
    private final Hashtable<Byte, Long> frequency = new Hashtable<Byte, Long>();

    /**
     * Responsible for reading the file and count the frequency of each byte in the file
     * @param filePath the file path to read
     * @throws IOException in case there is any error with file/file path
     */

    public void countBytesFrequency(String filePath) throws IOException {
        try {
            BufferedInputStream bis = new BufferedInputStream(new FileInputStream(filePath));
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = bis.read(buffer)) != -1) {
                for(int i =0; i < bytesRead; i++){
                    frequency.put(buffer[i], (frequency.getOrDefault(buffer[i], 0L)+1));
                }
            }

            bis.close();

        } catch (FileNotFoundException e) {
            System.out.println("Error in Opening the file");
            e.printStackTrace();
            throw new RuntimeException(e);
        }


    }

    public Hashtable<Byte, Long> getFrequency(){
        return this.frequency;
    }

}
