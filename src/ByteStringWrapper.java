//
// A wrapper class for the bytes and string, so that helper functions can change them.
//

import java.util.HashMap;
import java.nio.file.*;
import java.io.*;

public class ByteStringWrapper {

    //#region Variables

    public byte[] bytes;
    public String string;

    public HashMap<String, Character> decodeMap;

    //#endregion

    //#region Constructors

    ByteStringWrapper(byte[] _bytes, String _string) {
        bytes = _bytes;
        string = _string;
        decodeMap = null;
    }

    ByteStringWrapper(Path _filepath, HashMap<String, Character> _decodeMap) {
        decodeMap = _decodeMap;
        buildFromPath(_filepath);
    }


    //#endregion

    //#region Getters and Setters

    public String getString() {
        return string;
    }

    public int getStringLength() {
        return string.length();
    }

    public void appendString(String _string) {
        string = string + _string;
    }

    public byte[] getBytes() {
        return bytes;
    }

    public int getBytesLength() {
        return bytes.length;
    }

    //#endregion

    //#region Conversion

    // Converts a certain amount of "bits" within the string to bytes
    public void convertToBytes(int numBits) {
        // Create a string (of length of multiple 8) we can convert to bytes
        String workingString = string.substring(0, numBits);

        // Create a list of bytes to add to, basically a concat of old and new bytes
        byte[] workingBytes = new byte[bytes.length + numBits/8];

        // Fill start of workingBytes with the old bytes.
        for (int i = 0; i < bytes.length; i++) {
            workingBytes[i] = bytes[i];
        }

        // For each 8 "bits" in the string
        for (int i = 0; i < numBits; i+=8) {
            String piece = workingString.substring(i, i+8);

            // Convert 8 "bits" to byte
            byte b = (byte) Integer.parseInt(piece, 2);

            workingBytes[i/8 + bytes.length] = b;
        }

        // Update bytes
        bytes = workingBytes;

        // Only save remainder of string, that we didn't operate on
        string = string.substring(numBits, string.length());
    }

    // Pulls and processes one byte at a time to keep complexity linear.
    public String convertToString(int charCount) {
        // To store decoded characters
        char[] chars = new char[charCount];

        // Number of chars decoded
        int charsDecoded = 0;

        // Current byte to pull from
        int currByte = 0;

        String bufferString = "";

        String keyString = "";

        while (charsDecoded < charCount) {
            Byte b = bytes[currByte];
            currByte++;

            // Put the byte into the buffer as an 8-length String of "1"s and "0"s
            bufferString += String.format("%8s", Integer.toBinaryString(b & 0xFF)).replace(' ', '0');

            // While there are "bits" in the buffer
            while (bufferString.length()>0) {
                // Transfer a "bit" 
                keyString += bufferString.substring(0, 1);
                bufferString = bufferString.substring(1);

                if (decodeMap.containsKey(keyString)) {
                    chars[charsDecoded] = decodeMap.get(keyString);
                    keyString = "";
                    charsDecoded++;
                }

                // Stop once all characters have been decoded (keep from translating leading 0's)
                if (charsDecoded>=charCount) return String.copyValueOf(chars);
            }
        }

        // Return characters
        return String.copyValueOf(chars);
    }

    // Deprecated, no longer in use.
    // This was my original method to decode the binary file.
    // However, it took 1 minute 12 seconds to decode book1, since I loaded everything at once.
    // From it I learned how expensive some string operations can be, and how to avoid them in the updated version.
    public String convertToStringAndReturnOLD(int charCount) {
        // To store "0"s and "1"s
        String bufferString = "";

        // To store the conversion
        String outputString = "";

        // So that you don't over-decode the leading 0s
        int charsDecoded = 0;

        // For each byte in bytes[]
        for(byte b: bytes) {
            // Turn each byte into a string
            String binaryString = String.format("%8s", Integer.toBinaryString(b & 0xFF)).replace(' ', '0');
            // Add to bufferString
            bufferString += binaryString;
        }

        String toCharacter = "";


        while (bufferString.length() > 0) {
            // Put a "bit" into toCharacter
            toCharacter += bufferString.substring(0, 1);
            // Remove "bit" from bufferstring
            bufferString = bufferString.substring(1);

            // Decode
            if (decodeMap.containsKey(toCharacter)) {
                char c = decodeMap.get(toCharacter);
                toCharacter = "";
                outputString += c;
                charsDecoded++;
                if (charsDecoded==charCount) return outputString;
            }
        }

        return outputString;
    }

    
    //#endregion

    //#region Construction Helpers

    // Read bytes from file at filepath and construct bytes[]
    private void buildFromPath(Path filepath) {
        try {
        InputStream input = Files.newInputStream(filepath);

        bytes = input.readAllBytes();

        input.close();

        } catch (Exception e) {
            System.out.println("Error in building BSW: " + e);
        }
    }

    //#endregion

}
