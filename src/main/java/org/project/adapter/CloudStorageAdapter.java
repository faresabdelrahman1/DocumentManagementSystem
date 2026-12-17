package org.project.adapter;

import java.io.IOException;
import java.nio.file.Path;

public class CloudStorageAdapter implements DocumentStorage {

    private final ThirdPartyCloudClient client;

    public CloudStorageAdapter(ThirdPartyCloudClient client) {
        this.client = client;
    }

    @Override
    public void save(String name, byte[] data) throws IOException {
        client.uploadFile("/documents/" + name, data);   // other method name + path format
    }

    @Override
    public byte[] load(String name) throws IOException {
        return client.downloadFile("/documents/" + name);
    }
}

