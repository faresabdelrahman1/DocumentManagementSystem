package org.project.adapter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ThirdPartyCloudClient {

    public void uploadFile(String remotePath, byte[] content) throws IOException {
        Path file = Path.of("cloud-storage" + remotePath);
        Files.createDirectories(file.getParent());
        Files.write(file, content);
        System.out.println("[Cloud] Uploaded " + remotePath);
    }

    public byte[] downloadFile(String remotePath) throws IOException {
        return Files.readAllBytes(Path.of("cloud-storage" + remotePath));
    }
}

