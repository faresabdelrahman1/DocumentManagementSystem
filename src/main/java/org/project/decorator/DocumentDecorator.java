package org.project.decorator;

import org.project.model.Document;
import java.io.IOException;

public abstract class DocumentDecorator extends Document {
    protected final Document document;

    public DocumentDecorator(Document document) {
        super(document.getId(), document.getName(), document.getFilePath());
        this.document = document;
    }

    @Override
    public String getType() {
        return document.getType();
    }

    @Override
    public byte[] getContent() throws IOException {
        return document.getContent();
    }
}