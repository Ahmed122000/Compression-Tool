package org.example.utils;

import java.util.HashMap;
import java.util.Map;

public class HeaderMaker {


    Map<Byte, String> codes;


    public HeaderMaker(Map<Byte, String> codes){
        this.codes = codes;
    }

    /**
     * makeHeader function to make the header for the compressed file
     * @return header, a Hash table that contains mapping between :
     * 1. Huffman code
     * 2. its corresponding byte in the real file
     * and hold number of bits in the last byte in the compress file
     */
    public Map<String, Byte> makeHeader(){
        Map<String, Byte> header = new HashMap<String, Byte>();

        for(byte b: this.codes.keySet()){
            header.put(this.codes.get(b), b);
        }
        return header;
    }
}
