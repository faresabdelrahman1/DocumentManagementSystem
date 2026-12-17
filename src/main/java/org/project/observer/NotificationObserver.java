package org.project.observer;

import org.project.model.Document;

public class NotificationObserver implements DocumentObserver{

        @Override
        public void DocumentAdd(Document document) {

            System.out.println(
                    "Notification: New document added - "
                            + document.getName()
            );
        }

        @Override
        public void DocumentDelete(Document document) {

            System.out.println(
                    "Notification: Document deleted - "
                            + document.getName()
            );
        }

}
