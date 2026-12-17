package org.project.factory;

import org.project.model.*;

public class DocumentFactory {

        public static Document createDocument(DocumentType type,
                                              int id,
                                              String name,
                                              String filepath){

            switch (type){

                case PDF ->
                {
                    return new PdfDocument(id,name,filepath);
                }

                case WORD -> {
                    return new WordDocument(id,name,filepath);
                }

                case EXCEL -> {
                    return new ExcelDocument(id,name,filepath);
                }

                default -> {
                    return null;
                }

            }

        }
}
