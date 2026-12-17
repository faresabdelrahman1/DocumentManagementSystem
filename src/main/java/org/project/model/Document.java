package org.project.model;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public abstract class Document {

    private int id;
    private String name;
    private String filePath;


    public Document(int id, String name, String filePath) {
        this.id = id;
        this.name = name;
        this.filePath = filePath;

    }
    public void setId(int id) {
        this.id = id;
    }
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getFilePath() {
        return filePath;
    }

    public abstract String getType();


    public void displayInfo() {

        System.out.println("ID: " + id);
        System.out.println("Name: " + name);
        System.out.println("Path: " + filePath);
        System.out.println("Type: " + getType());
    }

    public byte[] getContent() throws IOException {
        return Files.readAllBytes(Path.of(filePath));
    }

    public void saveTo(Path target) throws IOException {
        Files.write(target, getContent());
    }
}

