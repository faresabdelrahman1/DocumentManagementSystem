
package org.project.gui;

import org.project.model.Document;
import org.project.observer.DocumentObserver;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class GuiNotificationObserver implements DocumentObserver {

    private final JFrame parent;

    public GuiNotificationObserver(JFrame parent) {
        this.parent = parent;
    }

    @Override
    public void DocumentAdd(Document document) {
        SwingUtilities.invokeLater(() ->
                ToastNotification.showToast(
                        parent,
                        "Document Added Successfully"
                )
        );
    }

    @Override
    public void DocumentDelete(Document document) {
        SwingUtilities.invokeLater(() ->
                ToastNotification.showToast(
                        parent,
                        "Document Deleted Successfully"
                )
        );
    }
}
