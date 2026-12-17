package org.project.observer;

import org.project.model.Document;

public interface DocumentObserver {
    void DocumentAdd(Document document);
    void DocumentDelete(Document document);
}
