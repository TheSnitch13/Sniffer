package com.javafx.sniffersnitch.utils;

public class HexFormatUtil {

    public static String convertToProfessionalDump(String rawHexDump) {
        if (rawHexDump == null || rawHexDump.strip().isEmpty()) {
            return "[Sin datos de volcado de red]";
        }

        String cleanInput = rawHexDump.replaceAll("[\\r\\n]+", " ").trim();
        String[] bytesArray = cleanInput.split("\\s+");

        StringBuilder sb = new StringBuilder();
        int totalBytes = bytesArray.length;
        int bytesPerLine = 16;

        for (int i = 0; i < totalBytes; i += bytesPerLine) {
            sb.append(String.format("%04X   ", i));

            StringBuilder hexPart = new StringBuilder();
            StringBuilder asciiPart = new StringBuilder();

            for (int j = 0; j < bytesPerLine; j++) {
                int currentIndex = i + j;

                if (currentIndex < totalBytes) {
                    String hexByte = bytesArray[currentIndex];
                    hexPart.append(hexByte).append(" ");

                    if (j == 7) {
                        hexPart.append(" ");
                    }

                    // 2. Traducción ASCII
                    try {
                        int byteVal = Integer.parseInt(hexByte, 16);

                        if (byteVal >= 32 && byteVal <= 126) {
                            asciiPart.append((char) byteVal);
                        } else {
                            asciiPart.append(".");
                        }
                    } catch (NumberFormatException e) {
                        asciiPart.append(".");
                    }
                } else {
                    hexPart.append("   ");
                    if (j == 7) hexPart.append(" ");
                }
            }

            sb.append(String.format("%-49s", hexPart.toString()))
                    .append("  ")
                    .append(asciiPart.toString())
                    .append("\n");
        }

        return sb.toString();
    }
}