package org.project.adapter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class LocalFileStorage implements DocumentStorage {

    private final Path root;

    public LocalFileStorage(Path root) throws IOException {
        Files.createDirectories(root);
        this.root = root;
    }

    // Only the file name is used, so a name like "../x" cannot escape the root folder
    private Path resolve(String name) {
        return root.resolve(Path.of(name).getFileName());
    }

    @Override
    public void save(String name, byte[] data) throws IOException {
        Files.write(resolve(name), data);
    }

    @Override
    public byte[] load(String name) throws IOException {
        return Files.readAllBytes(resolve(name));
    }


}
