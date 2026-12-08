import java.io.*;
import java.nio.file.*;
import java.util.Scanner;
import java.util.HashMap;
import java.util.PriorityQueue;
import java.time.Duration;
import java.time.Instant;

public class Main {
    public static void main(String[] args) {

    //#region GettingData

        // Initialize Scanner
        Scanner scnr = new Scanner(System.in);

        // Get filepath
        System.out.print("Enter a filepath: ");
        String path = scnr.next();
        System.out.println();

        // Get start time
        Instant startTime = Instant.now();

        HashMap<Character, Integer> map = new HashMap<Character, Integer>();

        int charCount = 0;

        // Get the characters in hashmap
        try {
        
        FileReader fr = new FileReader(path);
        
        char[] cbuf = new char[512];

        System.out.println("Fetching Data from " + path + "...");

        while (true) {
            int cnt = fr.read(cbuf);
            if (cnt==-1) break;

            charCount += cnt;

            for (int i = 0; i < cnt; i++) {
                char c = cbuf[i];
                if (map.containsKey(c)) {
                    int num = map.get(c);
                    map.put(c, num+1);
                } else {
                    map.put(c, 1);
                }
                
            }
        }

        fr.close();

        } catch (Exception e) {
            System.out.println("Error: " + e);
            System.out.println(e.getStackTrace());
            scnr.close();
            return;
        }

        scnr.close();

    //#endregion GettingData

    //#region Building Trie and Encoding

        System.out.println("Building Trie and Encoding...");

        PriorityQueue<Node> heap = new PriorityQueue<Node>();

        for (char c: map.keySet()) {
            Node node = new Node(c, map.get(c));
            heap.add(node);
        }

        while (heap.size() > 1) {
            Node left = heap.poll();
            Node right = heap.poll();

            Node combined = left.combineWith(right);
            heap.add(combined);
        }

        Node root = heap.poll();

        HashMap<Character, String> codedMap = new HashMap<Character, String>();

        AddressfromDFS(root, "", codedMap);

        // Flip hashmap for later decompression
        // Each unique key has a unique value, so we can do this.
        HashMap<String, Character> decodeMap = new HashMap<String, Character>();
        for (Character c: codedMap.keySet()) {
            decodeMap.put(codedMap.get(c), c);
        }

        

    //#endregion Building Trie and Encoding

    //#region Compress to .bin

        System.out.print("Compressing...");

        // Find folder that old file was in
        String[] oldPath = path.split("\\\\");
        String folderPath = "";
        for (int i = 0; i < oldPath.length - 1; i++) {
            folderPath += oldPath[i];
            if (i < oldPath.length - 2) folderPath += "\\";
        }

        // Extract the old file name
        String oldName = oldPath[oldPath.length - 1].substring(0, oldPath[oldPath.length-1].indexOf("."));

        // Holds bytes and the string. Used to encode and decode between them.
        ByteStringWrapper bsw = new ByteStringWrapper(new byte[0], new String(""));

        Path binaryFilePath = null;

        try {

        // Create new file with updated name, in same folder as old file
        File binFile = new File(folderPath, oldName + ".bin");
        OutputStream output = new FileOutputStream(binFile);
        binaryFilePath = Path.of(binFile.getPath());

        // Read old file
        FileReader fr = new FileReader(path);

        char[] cbuf = new char[512];

        // Read from file and put into encodedString
        while(true) {
            int count = fr.read(cbuf);
            if (count==-1) break;

            // For each character we read
            for (int i = 0; i < count; i++) {
                char c = cbuf[i];

                // Append that character to encodedString
                bsw.appendString(codedMap.get(c));
            }

            // encodedString now holds codes for each character
            // Farthest to get a multiple of 8 (bytes are 8 bits)
            int numBits = bsw.getStringLength() - bsw.getStringLength()%8;

            // Convert the "0"s and "1"s in encodedString to actual bytes in encodedBytes
            bsw.convertToBytes(numBits); 
        }

        // Pad remainder in encodedString with zeroes and convert to byte
        while (bsw.getString().length() < 8) {
            bsw.appendString("0");
        }
        bsw.convertToBytes(8);

        // Write encodedBytes[] to file
        output.write(bsw.getBytes());

        // Closing
        output.close();
        fr.close();

        } catch (Exception e) {
            System.out.println("Error in Compression: " + e);
            System.out.println(e.getStackTrace());
            return;
        }

        System.out.println("  done!");

    //#endregion 

    //#region Decompression

        System.out.println("Fetching binary Data from " + binaryFilePath + "...");

        // Create a new bsw by reading the binary file.
        bsw = new ByteStringWrapper(binaryFilePath, decodeMap);
        int totalBytes = bsw.getBytesLength();

        System.out.print("Decompressing...");

        try {

        // Get filepath to write to.
        File outputFile = new File(folderPath, oldName + "copy.txt");
        Path filepath = Path.of(outputFile.getPath());

        String outputString = bsw.convertToString(charCount);
        Files.writeString(filepath, outputString);

        } catch (Exception e) {
            System.out.println("Exception in Decompression: " + e.getStackTrace());
            System.out.println(e.getStackTrace());
            return;
        }

        System.out.println("  done!");
        System.out.println(oldName + ".bin and " + oldName + "copy.txt output to: " + folderPath + "\n");

    //#endregion

    //#region Info Printing

        System.out.println("----- Character count: " + charCount + " characters.");

        System.out.println("----- Byte count: " + totalBytes);

        System.out.println("----- Compression ratio: " + ((float) totalBytes / (float) charCount));

        System.out.println("----- Time to compress: " + (Duration.between(startTime, Instant.now()).toMillis() / 1000.0f) + " seconds.");

        // Print top 5 most common characters, their counts, and their codes
        System.out.println("----- Most common characters:");

        HashMap<Character, Integer> mapCopy = new HashMap<>(map);

        for (int i = 0; i < 5; i++) {
            char maxKey = 'a';
            int maxValue = 0;

            for (Character c: mapCopy.keySet()) {
                if (mapCopy.get(c) >= maxValue) {
                    maxKey = c;
                    maxValue = mapCopy.get(c);
                }
            }

            mapCopy.remove(maxKey);

        System.out.println("\t\'" + maxKey + "\'\n\t\tCount: " + maxValue + "\n\t\tCode: " + codedMap.get(maxKey));

        }

        System.out.println();

    //#endregion

    }

    //#region Building Trie and Encoding helper methods

    // Use DFS to give each character in the trie a value
    private static void AddressfromDFS(Node currNode, String currAddress, HashMap<Character, String> codedMap) {
        if (currNode.isLeaf()) {
            setAddress(currNode, currAddress, codedMap);
            return;
        }

        AddressfromDFS(currNode.getLeftChild(), currAddress + "0", codedMap);
        AddressfromDFS(currNode.getRightChild(), currAddress + "1", codedMap);
    }

    private static void setAddress(Node currNode, String currAddress, HashMap<Character, String> codedMap) {
        codedMap.put(currNode.getContents()[0], currAddress);
    }

    //#endregion

}
