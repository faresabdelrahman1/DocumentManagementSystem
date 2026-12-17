package org.project.adapter;

import java.io.IOException;

public interface DocumentStorage {
    void save(String name, byte[] data) throws IOException;
    byte[] load(String name) throws IOException;
}
