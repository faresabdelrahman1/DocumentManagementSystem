package org.project.service;

import org.project.adapter.CloudStorageAdapter;
import org.project.adapter.DocumentStorage;
import org.project.adapter.ThirdPartyCloudClient;
import org.project.decorator.CompressionDecorator;
import org.project.decorator.EncryptionDecorator;
import org.project.model.Document;
import org.project.model.User;
import org.project.repository.DocumentRepo;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.util.Arrays;

public class DocumentService {

    // Header byte written at the start of every exported .dms file
    public static final int FLAG_COMPRESSED = 1;
    public static final int FLAG_ENCRYPTED = 2;

    private DocumentRepo documentRepo;
    // The service only knows the DocumentStorage interface; the Adapter hides the cloud library
    private final DocumentStorage backupStorage = new CloudStorageAdapter(new ThirdPartyCloudClient());

    public DocumentService(){
        documentRepo=DocumentRepo.getInstance();
    }

    /** Adapter pattern in action: the backup goes through DocumentStorage, whatever is behind it. */
    public boolean backupDocument(User user, int id) throws IOException {
        if (!user.canSecure()) {
            System.out.println("Only admins can back up documents");
            return false;
        }

        Document document = documentRepo.findById(id);
        if (document == null) {
            System.out.println("Document not found");
            return false;
        }

        String fileName = document.getId() + "_" + new File(document.getFilePath()).getName();
        backupStorage.save(fileName, document.getContent());
        System.out.println("Backup saved: " + fileName);
        return true;
    }

    public void addDocument(User user, Document document){
        if (user.canAdd()){
            documentRepo.addDocument(document);
        }
        else {
            System.out.println("You cannot add documents,you have no access");
        }
    }

    public void displayDocuments(User user){
        if (user.canView()) {
            documentRepo.displayAllDocuments();
        }
        else {
            System.out.println("You cannot view documents. you have no access");
        }
    }

    public void deleteDocument(User user,int id){
        if (user.canDelete()){
            boolean deleted=   documentRepo.deleteDocument(id);
            if (deleted){
                System.out.println("Document deleted successfully");
            }
            else {
                System.out.println("Document not found");
            }

        }
        else {
            System.out.println("You cannot delete documents. you have no access");
        }
    }

    /**
     * Decorator pattern in action: wraps the document with the selected decorators.
     * Compression is applied first, then encryption (encrypted data cannot be compressed).
     */
    public boolean exportSecured(User user, int id, Path target,
                                 boolean compress, boolean encrypt, char[] password) throws IOException {
        if (!user.canSecure()) {
            System.out.println("Only admins can export secured copies");
            return false;
        }

        Document document = documentRepo.findById(id);
        if (document == null) {
            System.out.println("Document not found");
            return false;
        }

        Document decorated = document;
        int flags = 0;

        if (compress) {
            decorated = new CompressionDecorator(decorated);
            flags |= FLAG_COMPRESSED;
        }
        if (encrypt) {
            decorated = new EncryptionDecorator(decorated, password);
            flags |= FLAG_ENCRYPTED;
        }

        decorated.displayInfo();

        byte[] content = decorated.getContent();
        byte[] output = new byte[content.length + 1];
        output[0] = (byte) flags;
        System.arraycopy(content, 0, output, 1, content.length);

        Files.write(target, output);
        System.out.println("Secured file exported: " + target);
        return true;
    }

    /** Reads only the header byte of a .dms file, to know which steps are needed to restore it. */
    public int readFlags(Path source) throws IOException {
        try (InputStream in = Files.newInputStream(source)) {
            int flags = in.read();
            if (flags < 0 || (flags & ~(FLAG_COMPRESSED | FLAG_ENCRYPTED)) != 0 || flags == 0) {
                throw new IOException("This is not a secured DMS file");
            }
            return flags;
        }
    }

    /** Reverses exportSecured: decrypt first, then decompress. */
    public void restoreSecured(User user, Path source, Path target, char[] password)
            throws IOException, GeneralSecurityException {
        if (!user.canSecure()) {
            throw new SecurityException("Only admins can restore secured files.");
        }

        int flags = readFlags(source);
        byte[] file = Files.readAllBytes(source);
        byte[] data = Arrays.copyOfRange(file, 1, file.length);

        if ((flags & FLAG_ENCRYPTED) != 0) {
            data = EncryptionDecorator.decrypt(data, password);
        }
        if ((flags & FLAG_COMPRESSED) != 0) {
            data = CompressionDecorator.decompress(data);
        }

        Files.write(target, data);
        System.out.println("Document restored: " + target);
    }
}