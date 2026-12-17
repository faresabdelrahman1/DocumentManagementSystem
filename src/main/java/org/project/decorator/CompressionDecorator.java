package org.project.decorator;

import org.project.model.Document;
import java.io.*;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

public class CompressionDecorator extends DocumentDecorator {

    public CompressionDecorator(Document document) {
        super(document);
    }

    @Override
    public byte[] getContent() throws IOException {
        byte[] raw = document.getContent();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (GZIPOutputStream gzip = new GZIPOutputStream(out)) {
            gzip.write(raw);
        }
        return out.toByteArray();
    }

    public static byte[] decompress(byte[] data) throws IOException {
        try (GZIPInputStream gzip = new GZIPInputStream(new ByteArrayInputStream(data))) {
            return gzip.readAllBytes();
        }
    }

    @Override
    public void displayInfo() {
        document.displayInfo();
        System.out.println("Feature: Compressed (GZIP)");
    }
}